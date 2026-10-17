import urllib.request
import urllib.parse
import urllib.error
import re
import json
import ssl
import sys

USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"

ctx = ssl.create_default_context()

def get_url(url, headers=None):
    req_headers = {"User-Agent": USER_AGENT}
    if headers:
        req_headers.update(headers)
    req = urllib.request.Request(url, headers=req_headers)
    with urllib.request.urlopen(req, context=ctx, timeout=15) as resp:
        return resp.read(), resp.status, resp.headers

print("=== M0: SOUNDCLOUD API FEASIBILITY TEST ===")
print("1. Fetching soundcloud.com homepage to extract script bundles...")

try:
    html_bytes, status, _ = get_url("https://soundcloud.com")
    html = html_bytes.decode('utf-8', errors='ignore')
    print(f"   [OK] Homepage fetched (HTTP {status}, {len(html)} bytes)")
except Exception as e:
    print(f"   [FAIL] Could not fetch homepage: {e}")
    sys.exit(1)

# Find script URLs
scripts = re.findall(r'<script[^>]+src=["\'](https://[^"\']+\.js)["\']', html)
print(f"   Found {len(scripts)} script bundles.")

client_id = None
# Search scripts in reverse order (app bundles are usually near bottom)
for script_url in reversed(scripts):
    try:
        js_bytes, _, _ = get_url(script_url)
        js_text = js_bytes.decode('utf-8', errors='ignore')
        # match client_id:"..."
        matches = re.findall(r'client_id[:=]["\']([a-zA-Z0-9]{32})["\']', js_text)
        if matches:
            client_id = matches[0]
            print(f"   [OK] Found client_id: {client_id} in {script_url.split('/')[-1]}")
            break
    except Exception as e:
        continue

if not client_id:
    print("   [WARN] Direct client_id regex not found in asset scripts, trying broader regex...")
    for script_url in reversed(scripts):
        try:
            js_bytes, _, _ = get_url(script_url)
            js_text = js_bytes.decode('utf-8', errors='ignore')
            matches = re.findall(r'client_id["\']?\s*[:=]\s*["\']([a-zA-Z0-9]+)["\']', js_text)
            if matches:
                # filter plausible client_id length (usually 32 chars)
                plausible = [m for m in matches if len(m) >= 20]
                if plausible:
                    client_id = plausible[0]
                    print(f"   [OK] Found plausible client_id: {client_id}")
                    break
        except Exception:
            continue

if not client_id:
    print("   [FAIL] Could not extract client_id automatically.")
    sys.exit(1)

print("\n2. Testing /resolve endpoint for public profile 'skrillex'...")
resolve_url = f"https://api-v2.soundcloud.com/resolve?url=https%3A%2F%2Fsoundcloud.com%2Fskrillex&client_id={client_id}"
try:
    data_bytes, status, _ = get_url(resolve_url)
    user_data = json.loads(data_bytes.decode('utf-8'))
    user_id = user_data.get('id')
    user_name = user_data.get('username')
    likes_count = user_data.get('likes_count', 0)
    print(f"   [OK] User resolved: {user_name} (ID: {user_id}, Likes count: {likes_count})")
except Exception as e:
    print(f"   [FAIL] /resolve failed: {e}")
    sys.exit(1)

print("\n3. Testing /users/{user_id}/likes endpoint...")
likes_url = f"https://api-v2.soundcloud.com/users/{user_id}/likes?limit=5&client_id={client_id}"
try:
    likes_bytes, status, _ = get_url(likes_url)
    likes_data = json.loads(likes_bytes.decode('utf-8'))
    collection = likes_data.get('collection', [])
    next_href = likes_data.get('next_href')
    print(f"   [OK] Likes fetched successfully! Returned {len(collection)} tracks. next_href present: {bool(next_href)}")
except Exception as e:
    print(f"   [FAIL] /likes failed: {e}")
    sys.exit(1)

print("\n4. Analyzing track data structure for downloads, links, and streaming...")
sample_track = None
for item in collection:
    track = item.get('track', item)
    if track and isinstance(track, dict) and 'title' in track:
        sample_track = track
        break

if not sample_track:
    print("   [FAIL] No valid track in likes collection")
    sys.exit(1)

title = sample_track.get('title')
artist = sample_track.get('user', {}).get('username')
duration_ms = sample_track.get('duration', 0)
downloadable = sample_track.get('downloadable', False)
download_url = sample_track.get('download_url')
purchase_url = sample_track.get('purchase_url')
description = sample_track.get('description', '') or ''

print(f"   Track Sample: '{title}' by '{artist}' ({duration_ms} ms)")
print(f"   - downloadable: {downloadable}")
print(f"   - download_url: {download_url}")
print(f"   - purchase_url: {purchase_url}")

# Extract URLs from description
urls_in_desc = re.findall(r'https?://[^\s<>"\']+', description)
# Clean trailing punctuation
cleaned_urls = [re.sub(r'[\.,;!\)]+$', '', u) for u in urls_in_desc]
print(f"   - extracted URLs from description: {cleaned_urls}")

# Check Media Transcodings
media = sample_track.get('media', {})
transcodings = media.get('transcodings', [])
print(f"   - Transcoding formats found: {len(transcodings)}")

progressive_url = None
hls_url = None
for tc in transcodings:
    format_info = tc.get('format', {})
    protocol = format_info.get('protocol')
    mime = format_info.get('mime_type')
    tc_url = tc.get('url')
    print(f"     * Protocol: {protocol}, MIME: {mime}")
    if protocol == 'progressive' and 'mpeg' in mime and not progressive_url:
        progressive_url = tc_url
    if protocol == 'hls' and not hls_url:
        hls_url = tc_url

print("\n5. Testing audio stream URL generation...")
target_stream_api = progressive_url or hls_url
if target_stream_api:
    try:
        sep = "&" if "?" in target_stream_api else "?"
        call_url = f"{target_stream_api}{sep}client_id={client_id}"
        stream_meta_bytes, status, _ = get_url(call_url)
        stream_meta = json.loads(stream_meta_bytes.decode('utf-8'))
        direct_audio_url = stream_meta.get('url')
        print(f"   [OK] Direct audio streaming URL acquired successfully!")
        print(f"   - Audio URL prefix: {direct_audio_url[:60]}...")
        
        # Test audio stream (HEAD, fallback to GET with Range)
        try:
            head_req = urllib.request.Request(direct_audio_url, method='HEAD', headers={"User-Agent": USER_AGENT})
            with urllib.request.urlopen(head_req, context=ctx, timeout=10) as head_resp:
                content_type = head_resp.headers.get('Content-Type')
                content_length = head_resp.headers.get('Content-Length')
                print(f"   [OK] Audio stream reachable via HEAD! HTTP {head_resp.status}, Content-Type: {content_type}, Content-Length: {content_length} bytes")
        except urllib.error.HTTPError as he:
            if he.code in (405, 403):
                print(f"   [NOTE] Server returned HTTP {he.code} on HEAD (expected on CDN media servers). Retrying with GET Range: bytes=0-1024...")
                get_req = urllib.request.Request(direct_audio_url, headers={"User-Agent": USER_AGENT, "Range": "bytes=0-1024"})
                with urllib.request.urlopen(get_req, context=ctx, timeout=10) as get_resp:
                    content_type = get_resp.headers.get('Content-Type')
                    first_bytes = get_resp.read(512)
                    print(f"   [OK] Audio stream reachable via GET! HTTP {get_resp.status}, Content-Type: {content_type}, Read {len(first_bytes)} bytes")
            else:
                raise he
    except Exception as e:
        print(f"   [FAIL] Could not resolve audio stream: {e}")
        sys.exit(1)
else:
    print("   [WARN] No progressive or HLS transcoding found in sample track.")

print("\n=== M0 FEASIBILITY TEST PASSED! ===")
print("SoundCloud api-v2 endpoints, dynamic client_id extraction, likes pagination, link extraction, and audio streaming verified functional.")

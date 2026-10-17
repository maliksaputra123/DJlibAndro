import urllib.request
import urllib.parse
import json
import re
import ssl

ctx = ssl.create_default_context()
USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
CLIENT_ID = "V7f0p2q7JD4voO1Esqg6bwwtNYcYAtLC"

def search_tracks(query):
    url = f"https://api-v2.soundcloud.com/search/tracks?q={urllib.parse.quote(query)}&limit=10&client_id={CLIENT_ID}"
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(req, context=ctx, timeout=15) as resp:
        return json.loads(resp.read().decode('utf-8'))

print("=== M0: TESTING DIVERSE TRACK LINKS EXTRACTION ===")
print("Searching for tracks with free downloads / buy links...")
results = search_tracks("free download edit")
collection = results.get('collection', [])
print(f"Found {len(collection)} tracks to inspect.")

found_links_count = 0
for idx, track in enumerate(collection):
    title = str(track.get('title', 'Unknown')).encode('ascii', 'replace').decode('ascii')
    artist = str(track.get('user', {}).get('username', 'Unknown')).encode('ascii', 'replace').decode('ascii')
    downloadable = track.get('downloadable', False)
    buy_link = track.get('purchase_url')
    desc = track.get('description', '') or ''
    
    urls_in_desc = re.findall(r'https?://[^\s<>"\']+', desc)
    cleaned_desc_urls = [re.sub(r'[\.,;!\)]+$', '', u) for u in urls_in_desc]
    
    total_links = (1 if downloadable else 0) + (1 if buy_link else 0) + len(cleaned_desc_urls)
    if total_links > 0:
        found_links_count += 1
        print(f"\n[{found_links_count}] '{title}' by '{artist}'")
        if downloadable:
            print(f"    - [download_button] Direct download available")
        if buy_link:
            print(f"    - [buy_link] {buy_link}")
        for u in cleaned_desc_urls:
            netloc = urllib.parse.urlparse(u).netloc.lower()
            social_domains = {'instagram.com', 'www.instagram.com', 'twitter.com', 'www.twitter.com', 
                              'x.com', 'www.x.com', 'tiktok.com', 'www.tiktok.com', 'facebook.com', 
                              'www.facebook.com', 'spotify.com', 'open.spotify.com'}
            is_social = any(netloc == d or netloc.endswith('.' + d) for d in social_domains)
            cat = "social" if is_social else "download"
            print(f"    - [{cat}] {u}")

print(f"\nTotal tracks with extracted links: {found_links_count}/{len(collection)}")
print("=== EXTRACTION TEST COMPLETE ===")

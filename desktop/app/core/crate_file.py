import os
import json
import logging
from urllib.parse import urlparse

logger = logging.getLogger(__name__)

MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024  # 10 MB
MAX_TRACKS_COUNT = 5000

class CrateFileError(Exception):
    """Exception raised when .djcrate file is invalid or cannot be parsed."""
    pass

def parse_crate_file(file_path: str) -> dict:
    """Reads and parses a .djcrate file from the filesystem."""
    if not os.path.isfile(file_path):
        raise CrateFileError(f"File not found: {file_path}")

    file_size = os.path.getsize(file_path)
    if file_size > MAX_FILE_SIZE_BYTES:
        raise CrateFileError(f"File exceeds 10 MB limit ({file_size} bytes)")

    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            data = json.load(f)
    except json.JSONDecodeError as e:
        raise CrateFileError(f"Invalid JSON in crate file: {e}")
    except Exception as e:
        raise CrateFileError(f"Error reading file: {e}")

    return parse_crate_dict(data)

def parse_crate_dict(data: dict) -> dict:
    """Validates and standardizes a parsed .djcrate JSON structure."""
    if not isinstance(data, dict):
        raise CrateFileError("Root must be a JSON object")

    fmt = data.get("format")
    if fmt != "djcrate":
        raise CrateFileError(f"File format not supported: {fmt!r}")

    schema_version = data.get("schemaVersion")
    if schema_version != 1:
        raise CrateFileError(f"File format not supported (schemaVersion {schema_version})")

    crate = data.get("crate")
    if not isinstance(crate, dict):
        raise CrateFileError("Missing or invalid 'crate' object")

    crate_id = crate.get("id")
    crate_name = crate.get("name")
    if not crate_id or not crate_name:
        raise CrateFileError("Crate must have 'id' and 'name'")

    tracks_raw = data.get("tracks")
    if not isinstance(tracks_raw, list):
        raise CrateFileError("'tracks' must be a list")

    if len(tracks_raw) > MAX_TRACKS_COUNT:
        raise CrateFileError(f"Track count exceeds 5000 limit ({len(tracks_raw)} tracks)")

    cleaned_tracks = []
    for idx, raw_track in enumerate(tracks_raw):
        if not isinstance(raw_track, dict):
            continue

        sc_track_id = raw_track.get("scTrackId", idx)
        title = str(raw_track.get("title", ""))
        artist = str(raw_track.get("artist", ""))
        artwork_url = raw_track.get("artworkUrl")
        permalink_url = raw_track.get("permalinkUrl")

        # Validate link (HTTP/HTTPS only)
        link = raw_track.get("link")
        cleaned_link = None
        if isinstance(link, dict):
            url = link.get("url")
            if isinstance(url, str):
                parsed = urlparse(url.strip())
                if parsed.scheme in ("http", "https") and parsed.netloc:
                    cleaned_link = {
                        "url": url.strip(),
                        "kind": link.get("kind", "download"),
                        "host": link.get("host") or parsed.netloc,
                        "status": link.get("status", "alive")
                    }
                else:
                    logger.warning("Rejected non-http(s) URL in track %s: %s", sc_track_id, url)
            else:
                logger.warning("Track %s has non-string link url", sc_track_id)

        # Validate tags
        raw_tags = raw_track.get("tags")
        if isinstance(raw_tags, dict):
            status = raw_tags.get("status")
            cleaned_tags = {
                "genre": raw_tags.get("genre"),
                "energy": raw_tags.get("energy"),
                "vocal": raw_tags.get("vocal"),
                "status": status if status else "Untested"
            }
        else:
            cleaned_tags = {
                "genre": None,
                "energy": None,
                "vocal": None,
                "status": "Untested"
            }

        cleaned_tracks.append({
            "scTrackId": sc_track_id,
            "title": title,
            "artist": artist,
            "artworkUrl": artwork_url if isinstance(artwork_url, str) else None,
            "permalinkUrl": permalink_url if isinstance(permalink_url, str) else None,
            "link": cleaned_link,
            "tags": cleaned_tags
        })

    return {
        "format": "djcrate",
        "schemaVersion": 1,
        "crate": {
            "id": str(crate_id),
            "name": str(crate_name),
            "createdAt": crate.get("createdAt"),
            "exportedAt": crate.get("exportedAt")
        },
        "app": data.get("app", {"name": "djlibandro", "versionName": "1.5.0"}),
        "tracks": cleaned_tracks
    }

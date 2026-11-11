import os
import re
import json
import stat
import logging
from urllib.parse import urlparse
from typing import Any, Optional, Dict, List

logger = logging.getLogger(__name__)

MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024  # 10 MB
MAX_TRACKS_COUNT = 5000
MAX_JSON_DEPTH = 64

CRATE_ID_REGEX = re.compile(r"^[A-Za-z0-9][A-Za-z0-9_-]{0,63}$")
WINDOWS_RESERVED_NAMES = {
    "CON", "PRN", "AUX", "NUL",
    "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9",
    "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9"
}
# Strip ASCII control chars (except common whitespace like space) and Unicode bidi overrides
UNSAFE_CHAR_RE = re.compile(r"[\x00-\x08\x0b\x0c\x0e-\x1f\x7f\u202a-\u202e\u2066-\u2069]")


def strip_control_chars(val: str) -> str:
    """Removes control characters and directional overrides while keeping printable text."""
    return UNSAFE_CHAR_RE.sub("", val)


def is_valid_crate_id(value: Any) -> bool:
    """Validates crate ID against regex and Windows reserved device names."""
    if isinstance(value, int) and not isinstance(value, bool):
        value = str(value)
    if not isinstance(value, str):
        return False
    if not CRATE_ID_REGEX.match(value):
        return False
    if value.upper() in WINDOWS_RESERVED_NAMES:
        return False
    return True


def _clean_track_text(val: Any) -> str:
    """Converts text or numbers to safe string, stripping control characters."""
    if isinstance(val, str):
        return strip_control_chars(val)
    if isinstance(val, (int, float)) and not isinstance(val, bool):
        return str(val)
    return ""


def _check_json_depth(obj: Any, max_depth: int = MAX_JSON_DEPTH) -> None:
    """Iterative nesting depth guard to reject deeply nested JSON without hitting RecursionError."""
    stack = [(obj, 1)]
    while stack:
        current, depth = stack.pop()
        if depth > max_depth:
            raise CrateFileError(f"JSON nesting depth exceeds {max_depth} limit")
        if isinstance(current, dict):
            for v in current.values():
                if isinstance(v, (dict, list)):
                    stack.append((v, depth + 1))
        elif isinstance(current, list):
            for v in current:
                if isinstance(v, (dict, list)):
                    stack.append((v, depth + 1))


class CrateFileError(Exception):
    """Exception raised when .djcrate file is invalid or cannot be parsed."""
    pass


def is_safe_http_url(url: Any) -> bool:
    """Verifies that a URL has a valid http or https scheme and a host, without control characters."""
    if not isinstance(url, str):
        return False
    if UNSAFE_CHAR_RE.search(url):
        return False
    try:
        parsed = urlparse(url.strip())
        return parsed.scheme.lower() in ("http", "https") and bool(parsed.netloc)
    except Exception:
        return False


def clean_tag_value(val: Any) -> Optional[str]:
    """Cleans a tag value, removing control chars, stripping whitespace and returning None if blank."""
    if isinstance(val, str):
        s = strip_control_chars(val).strip()
        return s if s else None
    return None


def format_copy_tags(tags: Optional[dict]) -> str:
    """Formats track tags into Rekordbox My Tag clipboard line."""
    if not isinstance(tags, dict):
        tags = {}
    genre = clean_tag_value(tags.get("genre")) or "-"
    energy = clean_tag_value(tags.get("energy")) or "-"
    vocal = clean_tag_value(tags.get("vocal")) or "-"
    status = clean_tag_value(tags.get("status")) or "Untested"
    return f"GENRE: {genre} | ENERGY: {energy} | VOCAL: {vocal} | STATUS: {status}"


def format_status_with_marker(status: Optional[str]) -> str:
    """Applies textual marker to status values other than Untested."""
    st = clean_tag_value(status) or "Untested"
    st_lower = st.lower()
    if st_lower == "untested":
        return st
    elif st_lower == "proven":
        return f"★ {st}"
    elif st_lower == "flopped":
        return f"✕ {st}"
    else:
        return f"• {st}"


def format_chip_tag(tags: Optional[dict]) -> str:
    """Formats tag items for the chip tag, joined by ' · ' and skipping nulls."""
    if not isinstance(tags, dict):
        return "Untested"

    genre = clean_tag_value(tags.get("genre"))
    energy = clean_tag_value(tags.get("energy"))
    vocal = clean_tag_value(tags.get("vocal"))
    status_raw = clean_tag_value(tags.get("status")) or "Untested"
    status_marked = format_status_with_marker(status_raw)

    parts = [p for p in [genre, energy, vocal, status_marked] if p is not None]
    return " · ".join(parts) if parts else "Untested"


def parse_json_payload(raw_text: str) -> Any:
    """Parses JSON payload (handling BOM and deep nesting safely)."""
    cleaned = raw_text.lstrip("\ufeff")
    try:
        data = json.loads(cleaned)
    except RecursionError:
        raise CrateFileError(f"JSON nesting depth exceeds {MAX_JSON_DEPTH} limit")
    except json.JSONDecodeError as e:
        raise CrateFileError(f"Invalid JSON in crate file: {e}")
    _check_json_depth(data)
    return data


def parse_crate_file(file_path: str) -> dict:
    """Reads and parses a .djcrate file safely from the filesystem."""
    if not isinstance(file_path, str) or not file_path or "\x00" in file_path:
        raise CrateFileError("Invalid file path")
    if os.path.islink(file_path) or not os.path.isfile(file_path):
        raise CrateFileError(f"File not found: {file_path}")
    try:
        st = os.stat(file_path)
        if not stat.S_ISREG(st.st_mode):
            raise CrateFileError(f"Invalid regular file: {file_path}")
        file_size = st.st_size
    except OSError as e:
        raise CrateFileError(f"Error inspecting file: {e}")

    if file_size > MAX_FILE_SIZE_BYTES:
        raise CrateFileError(f"File exceeds 10 MB limit ({file_size} bytes)")

    try:
        with open(file_path, "r", encoding="utf-8-sig") as f:
            raw_text = f.read(MAX_FILE_SIZE_BYTES + 1)
    except CrateFileError:
        raise
    except Exception as e:
        raise CrateFileError(f"Error reading file: {e}")

    if len(raw_text.encode("utf-8")) > MAX_FILE_SIZE_BYTES:
        raise CrateFileError("File exceeds 10 MB limit")

    data = parse_json_payload(raw_text)
    return parse_crate_dict(data)


def parse_crate_dict(data: dict) -> dict:
    """Validates and standardizes a parsed .djcrate JSON structure."""
    _check_json_depth(data)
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
    raw_crate_name = crate.get("name")
    crate_name = strip_control_chars(str(raw_crate_name)).strip() if isinstance(raw_crate_name, str) else ""
    if not crate_name:
        raise CrateFileError("Crate must have 'name'")
    if not is_valid_crate_id(crate_id):
        raise CrateFileError("Crate id is not valid")

    tracks_raw = data.get("tracks")
    if not isinstance(tracks_raw, list):
        raise CrateFileError("'tracks' must be a list")

    if len(tracks_raw) > MAX_TRACKS_COUNT:
        raise CrateFileError(f"Track count exceeds 5000 limit ({len(tracks_raw)} tracks)")

    cleaned_tracks = []
    seen_track_ids = set()
    for idx, raw_track in enumerate(tracks_raw):
        if not isinstance(raw_track, dict):
            continue

        raw_id = raw_track.get("scTrackId")
        if isinstance(raw_id, int) and not isinstance(raw_id, bool):
            sc_track_id = raw_id
        elif isinstance(raw_id, str) and strip_control_chars(raw_id).strip() != "":
            sc_track_id = strip_control_chars(raw_id).strip()
        else:
            sc_track_id = f"idx-{idx}"

        sc_track_key = str(sc_track_id)
        if sc_track_key in seen_track_ids:
            logger.warning("Duplicate scTrackId %s encountered in track index %s, ignoring duplicate", sc_track_id, idx)
            continue
        seen_track_ids.add(sc_track_key)

        title = _clean_track_text(raw_track.get("title"))
        artist = _clean_track_text(raw_track.get("artist"))
        raw_artwork = raw_track.get("artworkUrl")
        raw_permalink = raw_track.get("permalinkUrl")

        # Sanitize artworkUrl and permalinkUrl (http/https only)
        artwork_url = raw_artwork.strip() if is_safe_http_url(raw_artwork) else None
        permalink_url = raw_permalink.strip() if is_safe_http_url(raw_permalink) else None

        # Validate link (HTTP/HTTPS only)
        link = raw_track.get("link")
        cleaned_link = None
        if isinstance(link, dict):
            url = link.get("url")
            if is_safe_http_url(url):
                parsed = urlparse(url.strip())
                cleaned_link = {
                    "url": url.strip(),
                    "kind": _clean_track_text(link.get("kind")) or "download",
                    "host": _clean_track_text(link.get("host")) or parsed.netloc,
                    "status": _clean_track_text(link.get("status")) or "alive"
                }
            else:
                logger.warning("Rejected non-http(s) URL in track %s: %s", sc_track_id, url)

        # Validate tags
        raw_tags = raw_track.get("tags")
        if isinstance(raw_tags, dict):
            status = clean_tag_value(raw_tags.get("status"))
            cleaned_tags = {
                "genre": clean_tag_value(raw_tags.get("genre")),
                "energy": clean_tag_value(raw_tags.get("energy")),
                "vocal": clean_tag_value(raw_tags.get("vocal")),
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
            "artworkUrl": artwork_url,
            "permalinkUrl": permalink_url,
            "link": cleaned_link,
            "tags": cleaned_tags
        })

    raw_app = data.get("app")
    app_info = raw_app if isinstance(raw_app, dict) else {}

    return {
        "format": "djcrate",
        "schemaVersion": 1,
        "crate": {
            "id": str(crate_id),
            "name": crate_name,
            "createdAt": clean_tag_value(crate.get("createdAt")),
            "exportedAt": clean_tag_value(crate.get("exportedAt"))
        },
        "app": app_info,
        "tracks": cleaned_tracks
    }

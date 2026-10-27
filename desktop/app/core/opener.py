import time
import logging
import webbrowser
from urllib.parse import urlparse
from typing import Callable, Optional, List, Dict, Any, Union

logger = logging.getLogger(__name__)

def is_safe_http_url(url: Any) -> bool:
    """Verifies that a URL has a valid http or https scheme and a host."""
    if not isinstance(url, str):
        return False
    try:
        parsed = urlparse(url.strip())
        return parsed.scheme in ("http", "https") and bool(parsed.netloc)
    except Exception:
        return False

def open_links(
    items: List[Union[Dict[str, Any], str]],
    open_fn: Optional[Callable[[str], Any]] = None,
    sleep_fn: Optional[Callable[[float], Any]] = None,
    on_progress: Optional[Callable[[int, int, Dict[str, Any]], Any]] = None,
    should_stop: Optional[Callable[[], bool]] = None,
    delay: float = 0.3
) -> Dict[str, Any]:
    """
    Opens links sequentially with a specified delay between tabs.

    Args:
        items: List of dicts (with 'id' and 'url') or string URLs.
        open_fn: Custom opener function (defaults to webbrowser.open_new_tab).
        sleep_fn: Custom sleep function (defaults to time.sleep).
        on_progress: Callback invoked after each successfully opened link: (opened_count, total_count, item).
        should_stop: Callback returning True if operation should be cancelled early.
        delay: Delay in seconds between opening tabs (default 0.3s).
    """
    if open_fn is None:
        open_fn = webbrowser.open_new_tab
    if sleep_fn is None:
        sleep_fn = time.sleep

    normalized_items = []
    skipped = []

    for idx, raw in enumerate(items):
        if isinstance(raw, dict):
            item_id = raw.get("id") if raw.get("id") is not None else raw.get("scTrackId", idx)
            url = raw.get("url")
        elif isinstance(raw, (list, tuple)) and len(raw) >= 2:
            item_id = raw[0]
            url = raw[1]
        else:
            item_id = idx
            url = str(raw)

        if not is_safe_http_url(url):
            skipped.append({
                "id": item_id,
                "url": url,
                "reason": "URL is not a valid http/https address"
            })
        else:
            normalized_items.append({
                "id": item_id,
                "url": url.strip()
            })

    total_valid = len(normalized_items)
    opened = []
    failed = []
    remaining = []
    stopped = False

    for i, item in enumerate(normalized_items):
        if should_stop and should_stop():
            stopped = True
            remaining.extend(normalized_items[i:])
            break

        # Sleep between links: only if at least one link has already been opened or attempted
        if i > 0:
            sleep_fn(delay)
            if should_stop and should_stop():
                stopped = True
                remaining.extend(normalized_items[i:])
                break

        try:
            open_fn(item["url"])
            opened.append(item)
            if on_progress:
                on_progress(len(opened), total_valid, item)
        except Exception as e:
            logger.error("Error opening link for item %s (%s): %s", item["id"], item["url"], e)
            failed.append({
                "id": item["id"],
                "url": item["url"],
                "error": str(e)
            })

    return {
        "opened": opened,
        "failed": failed,
        "skipped": skipped,
        "remaining": remaining,
        "stopped": stopped
    }

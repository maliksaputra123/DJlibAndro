import xml.etree.ElementTree as ET

tree = ET.parse('app/src/main/res/values/strings.xml')
root = tree.getroot()

unused = set([
    'tab_crates', 'action_edit', 'action_refresh', 'action_retry', 'action_copy',
    'action_purge', 'action_close', 'player_collapse', 'player_seek_bar',
    'player_download_links', 'player_no_download_links', 'inbox_title',
    'inbox_empty_title', 'inbox_empty_desc', 'inbox_scan', 'inbox_scanning',
    'inbox_move_to_queue', 'inbox_delete_track', 'queue_title', 'queue_empty_title',
    'queue_empty_desc', 'queue_action_crates', 'queue_clear_all', 'library_title',
    'library_empty_title', 'library_empty_desc', 'library_search_hint',
    'sources_url_hint', 'crates_title', 'crates_empty_title', 'crates_empty_desc',
    'crates_crate_name', 'diagnostics_empty', 'diagnostics_purge_dialog_title',
    'diagnostics_purge_dialog_desc'
])

to_remove = [child for child in root if child.tag == 'string' and child.get('name') in unused]
print(f'Found {len(to_remove)} unused strings to remove.')
for el in to_remove:
    root.remove(el)

with open('app/src/main/res/values/strings.xml', 'w', encoding='utf-8') as f:
    f.write('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n')
    for child in root:
        text = child.text or ''
        f.write(f'    <string name="{child.get("name")}">{text}</string>\n')
    f.write('</resources>\n')
print('Cleaned strings.xml successfully.')

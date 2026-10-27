# DJ Crate — Desktop Application (v0.1.0)

Companion desktop application for `djlibandro` (Windows) to import exported `.djcrate` files, inspect tagged tracks, and batch open download links in the default web browser.

## Requirements
- Windows 10 or 11 (64-bit)
- Python 3.10+ (tested on Python 3.14.7)
- Microsoft Edge WebView2 runtime
- `pywebview==6.2.1`

## Setup & Running from Source
1. Install dependencies:
   ```powershell
   pip install -r requirements.txt
   ```
2. Run the application:
   ```powershell
   python app/main.py
   ```

## Running the Packaged Executable
Run the pre-built standalone application (no Python installation required):
```powershell
.\dist\DJCrate\DJCrate.exe
```

To re-package the binary using PyInstaller:
```powershell
powershell -ExecutionPolicy Bypass -File build.ps1
```

## Running Tests
Run unit tests from the `desktop/` directory:
```powershell
python -m unittest discover tests
```
All unit tests execute without opening an actual browser window.

To run the offline local server end-to-end batch open validation suite:
```powershell
python tests/run_e2e_openall.py
```

## Features
- **Import `.djcrate`**: Click **Import**, use keyboard shortcut `Ctrl+O`, or drag and drop any `.djcrate` file directly onto the application window.
- **Preview Tracks & Tags**: Displays track artwork, titles, artists, link availability (`alive` / `dead`), and MyTag chips (`GENRE · ENERGY · VOCAL · STATUS`).
- **Open All Links**: Sequentially opens all download links in browser tabs with a 300 ms delay. Prompts for user confirmation if more than 25 links are present. Supports pausing with **Stop** and resuming with **Open remaining**.
- **Copy Tags**: One-click copying of formatted tag lines (`GENRE: X | ENERGY: Y | VOCAL: Z | STATUS: S`) to clipboard for manual entry into rekordbox My Tag.
- **Persistence**: Tracks opened state in `%APPDATA%\djcrate\state.json`. Re-importing a crate updates metadata while preserving existing opened track checkmarks (✓).

## Boundaries & Constraints
- Only `http` and `https` URLs are allowed (dangerous schemes like `javascript:`, `file:`, `data:` are strictly rejected).
- File size is limited to 10 MB and up to 5,000 tracks per crate.
- No background downloading, account synchronization, network server dependencies, or direct database manipulation of rekordbox.

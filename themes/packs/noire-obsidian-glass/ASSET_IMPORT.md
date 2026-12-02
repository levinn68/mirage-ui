# NOIRÉ · Obsidian Glass asset import

## Current integration state

The MIRAGE UI theme engine now contains the built-in **NOIRÉ · Obsidian Glass** preset and the public style catalog registers this pack as `integrated-beta`.

The source archive `NOIRE-Obsidian-Glass-Alpha02.zip` contains the binary payload prepared from the user-provided OX G4 MTZ source:

- 642 PNG app icons
- `default_wallpaper.jpg`
- `default_lock_wallpaper.jpg`
- source UI preview captures

Those binary files are **not copied into this Git branch yet**. The GitHub connector's text-file write path cannot faithfully transfer binary image files. Do not mark the pack as self-contained until these assets are copied into:

```text
themes/packs/noire-obsidian-glass/
├── icons/
├── wallpapers/
└── previews/
```

Keep the original filenames and package-name mappings. Do not ship HyperOS-only system overlay XML/resources as if they were portable Android assets.

## Import checklist

1. Copy the 642 PNG files to `icons/`.
2. Copy both wallpaper JPGs to `wallpapers/`.
3. Copy the preview JPGs to `previews/`.
4. Generate a SHA-256 manifest for every imported file.
5. Validate image decoding, dimensions, duplicate package mappings, and total uncompressed size.
6. Verify that the launcher resolves icon package names with a safe fallback.
7. Run Android unit tests and a debug build before publishing.

## Android boundary

This is a non-root theme pack. It can style MIRAGE UI and its own launcher surfaces. It cannot universally replace the Android/OEM secure lock screen, notification shade, system status bar, or control center.

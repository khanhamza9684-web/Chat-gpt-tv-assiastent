# Xbox Series X-Inspired Gaming Launcher

This is a specification for a separate Android TV gaming launcher. It must not replace Google TV Home. The design direction is Xbox only: do not include PlayStation branding, layouts, logos, symbols, or visual styling.

## Xbox-inspired visual identity

- Build an original dashboard inspired by the clean, dark, tile-based presentation of Xbox consoles.
- Use a dark graphite/black base, Xbox-style green accents, crisp typography, and restrained motion.
- Create an original gaming app icon and mark. Do not copy Microsoft's Xbox logo, wordmark, console artwork, or proprietary interface assets.
- Keep the design consistent across the app icon, startup screen, dashboard, store, browser, and settings.

## Launcher name and original logo

- Product name: **VOLTGRID**.
- Use the generated original VOLTGRID identity: an angular metallic V/lightning emblem framed by a geometric grid, with silver VOLT and neon-green GRID lettering.
- Keep the mark original and distinct from Microsoft's Xbox logo or any PlayStation identity. Use the emblem alone for the Android TV app icon and the full wordmark on splash/about screens.
- Logo palette: graphite black, metallic silver, and electric green. Ensure a simplified flat variant remains legible at small TV app-icon sizes.

## Selectable Xbox-era startup animations

Add a **Startup Animation** setting with three selectable themes, so the user can switch between them at any time:

1. **Original Xbox-inspired** — a nostalgic green glow and abstract, slowly forming light shape on a dark background.
2. **Xbox One-inspired** — a clean, smooth green light sweep with a refined, minimal reveal.
3. **Xbox Series X|S-inspired** — a modern, crisp green energy pulse and subtle geometric reveal.

Important implementation boundaries:
- These are original animations inspired by the visual mood of each Xbox era, not frame-for-frame copies of official boot screens.
- Do not use copied Xbox logos, console boot footage, proprietary animation assets, or original startup audio. Use an original abstract emblem and optional original sound, with sound off by default.
- Include a preview for each theme in Settings, a clear selected-state indicator, and a **Skip animation** option.
- Remember the user's selected theme between launches. Provide a setting to turn startup animation off entirely.
- Keep the startup sequence short and TV-friendly, avoid flashing or rapid strobing, and ensure it works with the remote and controller.
- The launcher's own startup animation runs only when this separate launcher app is opened; it does not replace or modify the TV's Google TV boot animation.

## Controller-first operation

The entire launcher must be usable with a Bluetooth or USB game controller and a standard TV remote. Controller support is a core requirement.

### Navigation and focus
- Support Android key events from common gamepads and TV remotes.
- D-pad and left stick move focus between tiles, tabs, lists, and controls. The right stick may scroll or navigate where appropriate.
- Show a clear, high-contrast focus outline and a subtle enlargement or highlight on the focused item.
- Keep focus order predictable. When a screen opens or closes, restore focus to the previous item or a sensible default.
- Map primary, secondary, menu, and view actions according to the connected controller's reported layout where possible. Show concise on-screen control hints.
- Back/Escape returns to the previous screen. Menu/Start opens contextual options when supported.
- No touch, mouse, or phone should be required for core features.
- Include a controller test/settings screen showing detected buttons and stick movement, with a way to reset the layout.

### Dashboard and game tiles
- Use a controller-navigable Xbox-style home dashboard with large game/app tiles and clear sections.
- Include a game library, recently used items, pinned favourites, and settings.
- Game tiles must be selectable and activatable with the controller's primary action.
- Show focus, selected, loading, unavailable, and launch-failed states.
- Keep XBLink easy to reach as the preferred game-streaming app. Use verified app intents/deep links only when supported. Otherwise open XBLink and explain the next step; never pretend a game launched directly.
- Do not intercept controller input while an external game or streaming app is in the foreground.

## Xbox Store shortcut and immersive store browser

- Add an **Xbox Store** tile to the launcher dashboard.
- Selecting Xbox Store opens the Store website inside the launcher's custom browser, not an external browser app.
- The Store browsing view must look and behave like a dedicated TV app: hide the browser's address bar, tabs, bookmark bar, and other desktop-style browser chrome while the Store page is open.
- Do not show a row of browser bookmarks across the top of the Store page. The Store page itself should occupy the available screen area.
- Provide a discreet controller-accessible browser menu for Back, Forward, Reload, Home, and Exit. Keep these controls out of the Store page's main viewing area until the user requests them.
- The Store shortcut should open the configured official Store website. Do not hard-code an unverified URL; confirm the intended official regional Store destination during implementation.
- Website availability, sign-in, purchases, and catalogue depend on Microsoft's current service, region, and account. Do not imitate a purchase flow or bypass authentication, regional restrictions, DRM, or other protections.

## Custom browser

- Include a separate **Browser** tile for ordinary web browsing.
- Normal browser mode may provide an address/search field, bookmarks/favourites, history, reload, Back/Forward, zoom, fullscreen, and settings.
- Bookmarks belong in the normal browser's home page or a controller-opened side/menu panel, not as a permanent top bar in the immersive Xbox Store view.
- Use the Android TV on-screen keyboard for text entry. Voice search is optional only if the device supports it and the user grants microphone permission.
- Support D-pad/left-stick focus navigation and primary-button activation for browser controls and page elements.
- Include private-session and clear-browsing-data controls. Ask for confirmation before downloading files.
- Some websites do not expose usable focus navigation or may not work in WebView. Show compatibility limitations honestly.

## Browser implementation and safety

Use Android WebView for the first version, with JavaScript disabled by default and enabled only for sites that require it. Keep Safe Browsing enabled where supported and use HTTPS. Do not bypass website sign-in, DRM, regional restrictions, or service protections. Test the Store website and any cloud-gaming service on the actual Xiaomi TV before claiming compatibility.

## Gaming services

- XBLink is the preferred streaming app.
- XBPlayer may be listed as an optional backup if installed by the user.
- Game availability depends on the selected service, region, catalogue, and account.
- Use verified Android intents/deep links only when the target app documents or exposes them.

## Status

This document is a feature specification, not a completed launcher, browser, or APK. The separate Xbox-inspired launcher still needs to be implemented, built, and tested on the target Xiaomi TV.

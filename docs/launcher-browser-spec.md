# Gaming Launcher — Remote-Friendly Browser

This is a feature specification for the separate Android TV gaming launcher. It does not replace Google TV Home.

## Visual identity and launcher logo

- Do not use a generic Android robot or Android-only app logo as the launcher's main identity.
- Create an original **PlayStation-inspired** gaming identity: a clean, angular geometric monogram, deep midnight-blue background, electric-blue highlights, and subtle light effects.
- The mark should feel like a premium console gaming dashboard and remain readable as a small TV app icon.
- Use original shapes and lettering. Do not copy Sony's official PlayStation logo, PlayStation wordmark, or protected console artwork.
- Use the same visual identity across the launcher splash screen, home screen, app icon, and settings.

## Controller-friendly experience

The launcher must work with a Bluetooth or USB game controller as well as a standard TV remote. Controller support is a core requirement, not an optional extra.

### Navigation and focus
- Support Android key events from common gamepads and TV remotes.
- Left stick and D-pad move focus between tiles, tabs, lists, and controls. The right stick may scroll or navigate where appropriate.
- A clear, high-contrast focus ring and a slightly enlarged focused tile make the current selection obvious from across the room.
- Keep a predictable focus order; when a screen opens or closes, restore focus to the previous item or move it to a sensible default.
- A/B-style primary and secondary buttons should follow the connected controller's reported layout where possible. Provide an on-screen control hint so users can see the active mapping.
- Back/Escape returns to the previous screen. Menu/Start opens the relevant options when supported.
- Do not require touch, a mouse, or a phone to use core launcher features. All important actions must be reachable using only the controller or TV remote.
- Include a controller test screen that shows detected buttons and stick movement, plus a setting to choose or reset the button layout.

### Game tiles and launching
- Game tiles must be selectable and activatable using the controller's primary button.
- Show visible focus, selected, loading, unavailable, and launch-failed states.
- Keep the XBLink tile easy to reach. If a verified per-game deep link is unavailable, open XBLink and explain the next step rather than pretending the game launched.
- Do not intercept controller input while an external game or streaming app is in the foreground.

### Browser controls
- D-pad/left stick moves between browser controls and page elements; the primary button activates the focused link or control.
- Back returns through browser history before leaving the browser, with a clear way to exit.
- Provide controller-accessible address/search, tabs (if included), bookmarks, reload, zoom, and settings.
- Web pages that do not expose usable focus navigation may remain difficult to control; show a compatibility notice rather than claiming every site is controller-ready.

### Accessibility and testing
- Use large text, generous spacing, strong focus contrast, and readable labels at typical TV viewing distance.
- Support both controller and remote input simultaneously.
- Test with common Bluetooth gamepads and the user's actual TV. Button mappings and browser/game compatibility can vary by controller, Android build, and streaming app.
- Do not claim universal compatibility until tested on the target Xiaomi TV and the actual XBLink version.

## Browser experience

- A dedicated **Browser** tile on the launcher home screen.
- TV-remote navigation: D-pad focus, OK/select, Back, and menu actions. Large focus outlines and generous spacing.
- A simplified address/search field. Typing uses the Android TV on-screen keyboard; voice search is optional only when the device supports it and the user grants microphone permission.
- Home page with editable shortcuts, including Xbox Cloud Gaming and user-selected sites.
- Bookmarks/favourites, recent history, reload, back, forward, zoom controls, and fullscreen.
- Clear browsing data and private-session controls.
- Downloads are not started automatically; show a confirmation before downloading files.
- External links open in the browser unless the user chooses another installed app.

## Browser implementation notes

Use Android WebView for the first version, with JavaScript disabled by default and enabled only for sites that require it. Keep Safe Browsing enabled where supported, use HTTPS, and do not bypass website sign-in, DRM, regional restrictions, or service protections. A WebView may not support every cloud-gaming website or controller feature; test the target service on the actual Xiaomi TV before promising compatibility.

## Gaming dashboard integration

- XBLink is the preferred streaming app.
- Game tiles should use a verified Android intent/deep link when XBLink provides one.
- If no supported per-game launch link exists, open XBLink normally and show the user the next step; do not pretend the game launched directly.
- The browser is a separate launcher feature and a fallback for compatible web services.

## Status

This document records the requested design. It is not an implemented browser, logo, APK, or TV installation. The repository currently contains the ChatGPT TV popup starter project; the separate gaming launcher, browser, and visual identity still need to be implemented and built.

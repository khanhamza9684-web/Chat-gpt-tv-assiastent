# Gaming Launcher — Remote-Friendly Browser

This is a feature specification for the separate Android TV gaming launcher. It does not replace Google TV Home.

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

This document records the requested design. It is not an implemented browser, APK, or TV installation. The repository currently contains the ChatGPT TV popup starter project; the separate gaming launcher and browser still need to be implemented and built.

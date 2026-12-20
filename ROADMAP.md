# Nyx roadmap (Stage 2 onward)

## Done
- v0.2.0: 15 working modules. v0.3.0: 18 more (combat macros, ESP, crosshair, config sharing...), first Mixins; see MODULES.md.

## Stage 2 - HUD editor + settings widgets (next)
- `HudElement` abstraction (id, anchor, offset, scale, visibility), registered in a `HudManager`; ModuleList becomes the first element.
- HUD editor screen: drag elements, snap to edges/center, anchor + scale controls; positions saved in the profile JSON.
- New settings: ColorSetting (HSV picker), StringSetting, KeybindSetting, multi-select ModeList; GUI widgets for each.
- Built-in HUD elements: watermark, coordinates, FPS/ping, keystrokes, armor, potion effects.

## Stage 3 - Premium ClickGUI
- Rounded rectangles + soft shadows (custom GUI pipeline), blur backdrop, smooth scroll, search bar, favourites.
- Per-category icons, animated toggles/sliders, notification toasts, theme presets.
- Profile manager tab (save/load/delete/import/export) wired to ConfigManager.profiles().

## Stage 4 - Branding + main menu (Mixin)
- Client mixin config, custom TitleScreen overlay/background, version + changelog panel, in-game watermark options.

## Stage 5 - Render/Mixin modules (ESP, nametags, Freecam, Freelook, Hitbox, FastUse...)
- Add real, tested modules category by category (Movement, Player, Render, World, Misc, then Combat), each with settings,
  description and keybind, using the existing `Module`/`listen()` architecture. Mixins are added only where an event is required
  (e.g. packet/render hooks) and each new Mixin is verified against the 1.21.11 Yarn mappings first.

## Quality gates (every stage)
- Verify every new Minecraft/Fabric call against Yarn 1.21.11+build.4 and Fabric API 0.141.7 before use.
- CI: `./gradlew build` on JDK 21; stub type-check for quick local verification.

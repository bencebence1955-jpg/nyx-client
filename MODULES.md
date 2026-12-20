# Nyx modules (v0.3.0)

Toggle from the ClickGUI (RIGHT SHIFT) or a keybind. Each module keeps its on/off state, keybind and settings in the saved config.
Modules marked (one-shot) run once when switched on and switch themselves off: bind them to a key.
Modules marked (mixin) use a small Mixin hook; see the note at the bottom.

## Combat
| Module | What it does | Settings |
|---|---|---|
| AimAssist | Smoothly steers your aim toward the best target in a view cone. | Range, FOV, Smoothing, Players/Hostiles/Animals, Visible only, Only while attacking |
| TriggerBot | Attacks when the crosshair is on a valid target and the weapon is charged. | Min cooldown, Players/Hostiles/Animals, Pause while using item |
| AutoTotem | Keeps a Totem of Undying in the off-hand. | Delay, Min health |
| InvTotem | With the inventory open, fills the off-hand and a chosen hotbar slot with totems. | Off-hand, Hotbar slot, Slot, Delay |
| HoverTotem | Hover a totem in the inventory and it moves to the off-hand. (mixin) | Delay |
| MaceSwap | Selects the Mace when you attack something. | Switch back |
| ShieldBreaker | Switches to an axe when the player you face is blocking, optionally hits. | Auto attack, Switch back |
| ElytraSwap | Swaps chest slot between Elytra and a chestplate. (one-shot) | - |
| Hitbox | Enlarges the area your crosshair can target (client-side picking). (mixin) | Expand, Players, Hostiles |
| AutoCrystal | Hold use with End Crystals: places on obsidian/bedrock, breaks crystals you aim at. | Delay, Place, Break |
| AnchorMacro | Hold use on a Respawn Anchor: charges with glowstone, then detonates. | Charges, Delay |

## Movement
| Module | What it does | Settings |
|---|---|---|
| Sprint | Sprints automatically. | Hunger check |
| AutoWalk | Holds forward. | - |
| Flight | Creative-style flight (singleplayer; most servers reject it). | Speed, Always flying |
| Speed | Sets ground speed along your input direction. | Multiplier, Ground only |

## Player
| Module | What it does | Settings |
|---|---|---|
| AutoEat | Eats safe hotbar food when hungry, restores your slot. | Eat below, Safe food only |
| AutoRespawn | Respawns after death. | Delay |

## Render
| Module | What it does | Settings |
|---|---|---|
| ClickGUI | The window interface. | Accent theme, Dim background, Animation speed |
| ModuleList | HUD list of enabled modules. | Side, Shadow, Watermark |
| InfoHud | HUD panel: coordinates, direction, FPS, speed. | Coordinates, Direction, FPS, Speed, Corner |
| Fullbright | Client-side night vision. | - |
| Zoom | Narrow FOV; your FOV is restored on toggle-off and on exit. | Zoom FOV |
| CustomFOV | FOV override up to 110; restored on toggle-off and on exit. | FOV |
| CustomCrosshair | Replaces the vanilla crosshair. | Style, Color, Size, Gap, Thickness, Outline |
| PlayerESP | Outlines other players through walls. (mixin) | - |
| MobESP | Outlines mobs through walls. (mixin) | Hostiles, Animals |
| SwingSpeed | Changes arm swing animation length (visual). (mixin) | Swing ticks |

## World
| Module | What it does | Settings |
|---|---|---|
| AutoTool | Switches to the fastest hotbar tool for the block you mine. | Switch back |

## Misc
| Module | What it does | Settings |
|---|---|---|
| AutoClicker | Repeats attacks on the entity under the crosshair while you hold attack. | CPS, Jitter, Respect cooldown |
| FastUse | Shortens the delay between item uses. (mixin) | Cooldown |
| CoordSnapper | Prints (and copies) your block coordinates. (one-shot) | Copy to clipboard |
| WeatherNotifier | Chat message when weather changes. | Rain, Thunder |
| ConfigShare | Export your whole config to the clipboard / import one. (one-shot) | Mode |
| ToggleMessages | Chat message when any module toggles. | - |
| Panic | Turns every module off. | - |

## Not built yet
- Needs world-rendering hooks (to be verified against 1.21.11): BlockESP, StorageESP, BlockEntityESP, DebugHoleESP, SusChunkFinder,
  ChunkFinder, RegionMap, NameTags, SpawnerNameTags, CustomBlockOutline, MotionBlur, HitParticles, CustomGlint, CustomAccessories, ArmorTrimHider.
- Needs camera/text Mixins: Freecam, Freelook, NameProtect, SkinProtect, SpawnerProtect.
- Needs text-input settings (planned in Stage 2): AutoTPA, ChatMacro, StaffList.
- Needs a more careful interaction routine: DoubleAnchor, MaceBomber.
- Not planned: FakePay, FakeStats, FakeRoles, GambleRigger (they fake information to deceive other players), SpotifyHUD (needs a Spotify login).

## Mixin note
PlayerESP, MobESP, Hitbox, SwingSpeed, FastUse and HoverTotem hook vanilla methods whose names I checked against Yarn 1.21.11+build.4
(Entity.isGlowing / getTargetingMargin, LivingEntity.getHandSwingDuration, MinecraftClient.itemUseCooldown, HandledScreen.focusedSlot).
If Minecraft crashes on startup mentioning "Mixin", send me the log (.minecraft/logs/latest.log) and I will fix it.

Many multiplayer servers prohibit combat and movement modules. Use them in singleplayer or where allowed.

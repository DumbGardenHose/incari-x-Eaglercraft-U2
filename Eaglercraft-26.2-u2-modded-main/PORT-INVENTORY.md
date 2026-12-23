# Incari port inventory · Eaglercraft 26.2 U2

Open Client from the pause menu or press F8 in a world. The Tools page includes
the module browser, HUD editor, themes, profiles, local chat, waypoints,
schematics, scoreboard layout and renderer performance controls. The HUD editor also offers global scale.

## Implemented client features

| Incari feature | Eaglercraft implementation |
| --- | --- |
| theme | Searchable module browser, presets, editable colors, opacity, rounding, theme codes, font selection and three local profiles. |
| fpsdisplay, coordinates | FPS, XYZ, direction and clock panels with draggable HUD positions. |
| keystrokes, cps | Bound movement-key display and rolling physical left/right click counts. |
| armorpotionview | Armor and main-hand icons, durability percentages, effect names, levels and durations. |
| minimap, waypoints | Local terrain map with colored markers, editable session waypoints, world labels, optional beams and nearest-marker distance. Minimap zoom and display size are adjustable. |
| glintcolor | Configurable local enchantment shimmer tint. Resource packs that replace the glint shader may override it. |
| crosshair, blockoutline | Crosshair styles, size and color; outline width, color and opacity. |
| motionblur | Opt-in temporal world-frame blending driven by camera movement. Strength is adjustable. The hand and HUD are drawn afterward. This is screen-space persistence, without depth reprojection. |
| customsky | Sky tint and strength, plus OptiFine/MCPatcher world0 cube layers with blend modes, weather, fades and rotation. Resource-pack rendering needs browser verification. |
| fullbright, nofog, nohurtcam, lowfire | Brightness, atmospheric fog, hurt tilt and fire overlay controls. |
| norender, shulkertooltips | Particle visibility and container-content previews. |
| customscoreboard, clearchat | Sidebar visibility, position and scale; local chat clearing and background controls. |
| zoom, freelook | Configurable zoom key, magnification, hold/toggle and easing; independent camera rotation with hold/toggle and a rebindable key. |
| schematics | Read .litematic, .schem and .nbt, move/rotate/mirror and show textured translucent ghost blocks. Opacity and outlines are adjustable. Wrong occupied blocks have red outlines. Materials lists show estimated remaining, total and carried quantities. Scan loaded chunks in slices. Save up to five named placements per file and dimension. |
| saturation, togglesprint | Food saturation indicators and the game's sprint/sneak key modes. |
| oldtextures | Programmer Art toggle when a compatible pack is available. |
| weatherchanger | Local weather preview with world, clear, rain, thunder and snow modes, plus a held visual hour. |

## Renderer and performance work

- Stable radix sorting for translucent quad distances, with insertion sort for
  small inputs and the original merge-sort path available for comparison.
- Cached terrain draw allocation metadata per compiled section. Upload
  callbacks invalidate the cache when allocations change, including sorted
  index uploads. The frame still builds visibility-dependent draw commands.
- Terrain layers share one section-uniform callback per frame. The WebGL2
  draw loop reuses consecutive vertex slices and skips redundant element-buffer
  binds when the same VAO and index buffer remain bound.
- One frame timestamp and shared view matrix for terrain uniforms, avoiding
  repeated clock calls and matrix copies per visible section.
- Experimental particle instancing packs one 56-byte record per particle and
  expands quads in the vertex shader. Enable it under Tools → Performance.
  The default remains the existing renderer. Unsupported particle pipelines
  fall back to that renderer. Browser rendering and speed remain unverified.
- Atlas updates collect changed animated sprites once and reuse the list across
  mip levels. Animation visibility tracking remains unimplemented.
- Rounded client panels submit one GUI render state with cached corner
  geometry. HUD text widths and unchanged direction/waypoint labels are cached.
- Minimap refreshes on nearby block/chunk changes or movement, samples loaded
  chunks in slices, and skips unchanged texture uploads. A five-second
  refresh provides a fallback.
- Terrain cache and radix switches are available under Tools → Performance
  for the current session. Existing target worker meshing remains in place.
  WebGL2 still issues individual draws. No GPU multi-draw, facing-run culling,
  compact vertex format, sprite visibility tracking, HUD
  render-target cache or closed-chest meshing has been added.

## Remaining work and limitations

- Full Incari terrain multi-draw backend, facing-run culling, compact vertex
  format, sprite animation visibility tracking, HUD
  render-target caching and closed-chest meshing have not been ported.
  The target already contains its own worker mesher and scheduling.
- Full replay recording/playback and Incari account-based messaging
  remain unimplemented. Chat Tools opens standard server chat when permitted
  and provides a searchable snapshot of the local server-chat history. The
  Incari account service is closed source and no compatible endpoint was supplied.
- Cooldown/reach displays, hitboxes, hit color/effects, legacy animations,
  short items, low shield and shield/totem presentation remain unported.
  Fast Crystal, multiplayer automation and server-restriction bypass features
  remain excluded.
- Schematics cover a 12-block radius and at most 256 differences. Fluids
  and block entities use a glass fallback. Material estimates subtract matching
  blocks in loaded chunks only. Unloaded or out-of-bounds blocks remain counted
  as needed. Hover over Load to see saved coordinates. Saved positions are
  restored manually and scoped by file and
  dimension, so check the world before restoring. A browser-safe palette
  upgrader handles selected vanilla block renames from data versions 1451 and
  later. Full data fixing, property migrations and pre-flattening formats
  remain unimplemented.
- Weather and held time use separate visual attribute sampling for sky, fog,
  clouds and lightmap. Held time applies to the overworld clock timeline.
  Simulation, weather sounds and server state are unchanged. Programmer Art
  requires an available pack.
- Sky layers currently support the overworld folder only. Biome, height, day
  and transition conditions are not applied. The HUD and minimap have simplified layout options. Waypoints last for the
  current level session. Local messages are never sent to other players.
- No in-game browser test or performance benchmark has been run. Actual
  frame-rate and visual parity are unverified. The temporal blur shader and
  framebuffer behavior also require browser verification.

## Verification

Java compilation and resource processing are checked with Gradle. A standalone
sort test compares 600 randomized cases against stable reference sorting and
checks the fallback. Particle layout, schematic rename and sky layer parser
smoke tests cover their CPU-side data paths.
The schematic reader smoke test covers structure,
Sponge and Litematic formats and malformed input.

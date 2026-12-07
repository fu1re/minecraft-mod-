settings 1 - v1.1.0 (source)

WHAT CHANGED
Old: extra keys were polled with GLFW once per game tick (20/s) -> up to 50ms
     delay, and fast taps could be missed.
New: extra keys hook KeyBinding.onKeyPressed / setKeyPressed, the same events
     vanilla uses, so they fire the instant the key event arrives.

HOW TO BUILD
1. Go to https://fabricmc.net/develop , pick Minecraft 1.21.11, Yarn mappings,
   mod id "settings_1", package "com.settings1". Download the template.
2. In that template, replace src/main/java and src/main/resources with the
   ones in this zip (delete the template's example mod/mixin files).
3. Run:  ./gradlew build
4. Your jar is in build/libs/ (use the one WITHOUT "-sources").
5. Put it in .minecraft/mods with Fabric API.

Your saved binds go to  config/settings_1_binds.json  (old binds from the
previous version used the same format, so they should carry over if the old
file was named the same; otherwise just re-add them).

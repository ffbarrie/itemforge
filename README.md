# ItemForge

A Fabric mod for Minecraft 26.4.

- Mod ID: `itemforge`
- Base package: `org.acm.barrie.itemforge`
- Toolchain: Java 25, Gradle 9.8 (wrapper), Fabric Loom 1.19, Fabric Loader 0.20.1, Fabric API 0.169.3+26.4

## Run

```
./gradlew runClient     # dev game with the mod loaded
./gradlew runServer     # dedicated server check (catches client-only code leaks)
./gradlew build         # jar in build/libs/ (use the one without -sources)
```

## Layout

```
src/main/java/org/acm/barrie/itemforge/
  ItemForge.java              common entrypoint, MOD_ID, LOGGER, id()
  item/ModItems.java          item declarations + register() helper
  item/ModCreativeTabs.java   the "ItemForge" creative tab
  mixin/                      common mixins (list them in itemforge.mixins.json)
src/client/java/org/acm/barrie/itemforge/client/
  ItemForgeClient.java        client-only entrypoint
  mixin/                      client mixins (itemforge.client.mixins.json)
src/main/resources/assets/itemforge/
  items/<name>.json           client item definition -> model
  models/item/<name>.json     item model -> texture
  textures/item/<name>.png    16x16 texture
  lang/en_us.json             display names
```

## Adding an item

1. `ModItems`: `public static final Item MY_ITEM = register("my_item", Item::new, new Item.Properties());`
2. `ModCreativeTabs`: `output.accept(ModItems.MY_ITEM);`
3. Add `items/my_item.json`, `models/item/my_item.json`, `textures/item/my_item.png`
4. Add `"item.itemforge.my_item": "My Item"` to `lang/en_us.json`

Versions come from https://fabricmc.net/develop — update `gradle.properties` when you move to a new Minecraft release.

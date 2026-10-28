# EnchantedWitchcraftPatcher

## What is Patched?

1. Middle-Click with a mouse throws a null on Fabric due to `Supplier<? extends ItemLike> seedItem` being null. `CropBlockAgeFiveMixin` fixes that by actively checking for null and replacing value from ResourceLocations.

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.

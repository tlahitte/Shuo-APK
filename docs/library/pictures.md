# Picture mode

The Images tab is a separate offline collection. It has 677 pictures across
11 sections. The colored tabs on the left change section. Tap the eye to
hide captions, or use the magnifier to search labels and section titles in
the current interface language. Search ignores accents. Tap a tile to cross
out the illustration with a red circle and slash. Tap again to remove it.
Several pictures can be crossed out at once. Marks follow each illustration
across search and sections and clear when leaving picture mode.

This collection is independent of the editable phrase library. It does not
change the Room schema, phrase history, favorites, or JSON imports and exports.

| Section | Pictures |
| --- | ---: |
| Transport | 54 |
| Food | 78 |
| Drinks and snacks | 58 |
| Lodging | 51 |
| Emergencies | 65 |
| Shopping | 53 |
| Clothes | 41 |
| Around town | 58 |
| Outdoors | 76 |
| Sports and leisure | 62 |
| Essentials | 81 |

Captions were written and reviewed with AI assistance in French, English,
Spanish and Italian. Some gestures and symbols have different meanings across
cultures. Confirm important details such as food allergies with the other person.

## Artwork

The three-dimensional illustrations are from
[Microsoft Fluent Emoji](https://github.com/microsoft/fluentui-emoji/tree/1ffb34c752ecf5d402f04cfb4b392c77f57c54bc/assets),
copyright Microsoft Corporation. The [MIT license](../../app/src/main/assets/fluent-emoji-license.txt)
is bundled in the APK. The source files are 256 px wide PNGs from the 3D folders,
using the Default variant where multiple skin tones are available. They were
converted to transparent WebP at quality 94. Resource names use the upstream
folder name in lowercase, with spaces and hyphens changed to underscores and
a `pic_` prefix. Navigation and section icons use [Lucide](../licenses/lucide.txt).

## Adding a picture

1. Add its WebP under `app/src/main/res/drawable-nodpi`.
2. Add the same string key to `pictures.xml` under `values` (French), `values-en`,
   `values-es` and `values-it`. Captions also act as accessible names.
3. Add a drawable and label pair to the appropriate section in
   [PictureCatalog.kt](../../app/src/main/java/com/shuo/travel/ui/pictures/PictureCatalog.kt).
   Use each drawable once so search results have unique grid keys.
4. Test labeled and image-only layouts in both themes. Keep the most useful
   items at the top of each section.

# Changelog

## [0.10.0] — 2026-12-12

#### ⚠️ Breaking Changes

- Raised the Kotlin language and API versions from 2.0 to 2.2.
- Dropped the `macosX64` target.
- The new award fields break JVM binary compatibility. Recompile code that calls the constructors
  or `copy` methods of `Event` and `Game`.

#### 🚀 New Feature

- Added IGDB award endpoints to look up nominations and wins by game or ceremony.
  See [Game Awards Now Live on IGDB](https://medium.com/igdb/game-awards-now-live-on-igdb-a37c151c4b13).

  * [`award_categories`](https://api-docs.igdb.com/#award-category)
  * [`award_category_icons`](https://api-docs.igdb.com/#award-category-icon)
  * [`award_category_types`](https://api-docs.igdb.com/#award-category-type)
  * [`award_category_type_icons`](https://api-docs.igdb.com/#award-category-type-icon)
  * [`award_ceremonies`](https://api-docs.igdb.com/#award-ceremony)
  * [`award_entries`](https://api-docs.igdb.com/#award-entry)
  * [`award_series`](https://api-docs.igdb.com/#award-series)
- Added `Event.award_ceremony` and `Game.award_entries`.

#### 🤖 Dependencies

- Kotlin 2.5.0.
- Ktor 3.6.2.
- Gradle 9.9.4.
- AGP 9.5.3.
- Updated other internal dependencies

## [0.9.0] — 2026-11-19

#### 🚀 New Feature

- Added the `wasmJs` target.
- Added `image_type` to distinguish [cover, logo and artwork variants](https://medium.com/igdb/every-cover-tells-a-story-expanded-cover-logo-data-on-igdb-830a0faa9841).
  Use it in place of the deprecated `Artwork.artwork_type`.
- Added `Game.executables` to look up executable files by store and platform.
  IGDB announced [Steam and Linux compatibility ratings](https://medium.com/igdb/see-how-your-games-run-on-steam-deck-steam-machine-and-linux-dd263eba5e6e)
  for a future API update.
- Added `Company.company_size` and `Company.company_type_histories`.
- Added the following IGDB endpoints.
  * [`age_rating_content_description_types`](https://api-docs.igdb.com/#age-rating-content-description-type)
  * [`artwork_types`](https://api-docs.igdb.com/#artwork-type)
  * [`company_sizes`](https://api-docs.igdb.com/#company-size)
  * [`company_types`](https://api-docs.igdb.com/#company-type)
  * [`company_type_histories`](https://api-docs.igdb.com/#company-type-history)
  * [`entity_types`](https://api-docs.igdb.com/#entity-type)
  * [`executables`](https://api-docs.igdb.com/#executable)
  * [`image_types`](https://api-docs.igdb.com/#image-type)
  * [`logos`](https://api-docs.igdb.com/#logo)
  * [`reports`](https://api-docs.igdb.com/#report)
  * [`report_types`](https://api-docs.igdb.com/#report-type)

  This schema update is binary incompatible on the JVM. The new fields change the signatures of
  constructors and `copy` methods on models such as `Artwork` and `Game`. Recompile code that calls them.

- Raised the minimum Kotlin language and API versions from 1.9 to 2.0.
- Raised the JVM target from Java 11 to Java 17.

Thanks to [Maicol Battistini (@maicol07)](https://github.com/maicol07) for adding `wasmJs` support and 11 new IGDB endpoints!

#### 🤖 Dependencies

- Kotlin 2.4.21
- Wire 7.2.2
- Ktor 3.6.1
- OkHttp 5.5.1
- Okio 3.18.2
- Updated other internal dependencies

## [0.8] — 2025-02-23

#### 🚀 New Feature

- Updated schema and added new endpoints:
  * age_rating_category
  * age_rating_content_descriptions_v2
  * age_rating_organizations
  * character_genders
  * character_species
  * company_statuses
  * date_formats
  * external_game_sources
  * game_release_formats
  * game_statuses
  * game_types
  * platform_types
  * release_date_regions
  * website_types

  This change is binary incompatible.

#### 🤖 Dependencies

- Kotlin 2.1.10
- Wire 5.3.0
- Updated other internal dependencies

## [0.7] — 2025-01-15

### Added

- ["GameTimeToBeat"](https://api-docs.igdb.com/#game-time-to-beat) endpoint.

### Changed

- Package and maven coordinates have been changed.
  Replace the prefix "ru.pixnews.igdbclient" in all imports to "at.released.igdbclient".  
  New maven group: "at.released.igdbclient"

- Bump dependency versions:
    * AGP 8.7.3
    * Kotlin 2.1.0
    * AtomicFU 0.27.0
    * Wire 5.2.1
    * Okio 3.10.2
    * Ktor 3.0.3
    * orgjson 20250107
    * Kotlinx.serialization 1.8.0
    * kotlinx-coroutines 1.10.1
    * Other internal dependencies

## [0.6] — 2024-07-03

### Added

- ["Popularity Primitives"](https://api-docs.igdb.com/#popularity-primitive) and
  ["Popularity Types"](https://api-docs.igdb.com/#popularity-type) endpoints.

### Changed

- Bump dependency versions:
  * AGP 8.2.2
  * Kotlin 2.0.0
  * Wire 4.9.9
  * Okio 3.9.0
  * Ktor 2.3.12
  * orgjson 20240303
  * Kotlinx.serialization 1.7.1
  * kotlinx-coroutines 1.8.1
  * AtomicFU 0.25.0
  * Other internal dependencies

## Version 0.5

_2024-01-05_

* New: experimental Dumps API support
* Upgrade: Bump dependency versions
  * Kotlin 1.9.22
  * Kotlinx.serialization 1.6.2
  * Ktor 2.3.7
  * Okio 3.7.0
  * AGP 8.2.1

## Version 0.4

_2023-11-25_

* Add new endpoints: collection types, memberships and relations
* Upgrade: Bump dependency versions
  * Kotlin 1.9.21
  * Kotlinx.serialization 1.6.1
  * Ktor 2.3.6
  * Wire 4.9.3
  * AGP 8.1.4
  * orgjson 20231013

## Version 0.3

_2023-10-11_

 * New: Support for IGDB Gaming Events API
 * New: DSL for forming a list of requested fields (`fields(Game.field.all)`)
 * Fix: Restored Dokka documentation
 * Upgrade: Bump dependency versions
   * Kotlin 1.9.10
   * Kotlinx.serialization 1.6.0
   * Ktor 2.3.5
   * Okio 3.6.0
   * Wire 4.9.1

## Version 0.2

_2023-08-31_

 * Fix: Disabled "where" clause escaping (Issue #31 by @maicol07)
 * Upgrade: Bump dependency versions
   * okio 3.5.0
   * ktor 2.3.3
   * kotlinx-coroutines 1.7.3

## Version 0.1

_2023-07-24_

 * Initial release. API is subject to change.

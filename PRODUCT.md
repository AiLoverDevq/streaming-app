# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

People using Vesper on an Android TV from a couch, primarily with a TV remote and D-pad.

## Product Purpose

Vesper is an original local-first Android TV streaming application foundation. The current release provides a local media library experience, profile selection, favorites, playback progress, and a local generated audio sample for playback testing.

## Positioning

A remote-first TV media shell designed around fast discovery and reliable local playback. It is not currently connected to a third-party streaming catalog or provider.

## Operating Context

The app runs full-screen in landscape on Android TV / Google TV hardware. The remote and D-pad are the primary input; focus position and Back navigation must remain predictable. The current test device is a TCL Google TV reported as Android TV 12, but its exact model is not yet verified.

## Capabilities and Constraints

- Jetpack Compose application with modules for home, player, local database, model contracts, player engine, and design.
- Room stores the local fictional catalog, favorites, and playback progress; DataStore stores the selected local profile.
- The only playable item is the bundled generated local audio sample, “Signals from the North”.
- Other catalog cards are fictional browse-only placeholders, not real streaming titles.
- No network permission, streaming provider, remote catalog, subscription, account login, or remote artwork service is configured.
- Preserve D-pad navigation, high-visibility focus, Enter/Select activation, Back behavior, profile selection, details, favorites, and playback progress.
- Existing implementation uses Jetpack Compose; redesign can replace the current presentation layer without changing repository or playback contracts.

## Brand Commitments

The product name is Vesper. The user explicitly requests a complete replacement of the current visual identity, using Netflix TV interface screenshots as a design reference for cinematic composition and remote-first browsing, but without copying Netflix branding, logos, artwork, or proprietary assets. The user explicitly rejects the current generic Material 3 visual treatment and wants a distinct custom Vesper design system.

## Evidence on Hand

- Repository README.md and docs/ARCHITECTURE.md describe the implemented local-first product and boundaries.
- Screenshot reference: docs/design/references/netflix-tv-home-reference.jpg, downloaded from a 2025 news article about Netflix's TV redesign. It is a visual reference only and is not a Vesper asset.
- No licensed photographic Vesper catalog artwork is currently supplied; existing poster artwork is generated Canvas placeholder art.
- The physical TV is reachable over ADB when awake, but can go offline in standby.

## Product Principles

- Content is the visual focus; chrome stays quiet.
- D-pad focus must be obvious and spatially predictable.
- Every visible action must do what its label promises.
- Browse-only sample content must never be represented as a real streaming catalog.
- Keep startup and focus movement responsive on entry-level TV hardware.

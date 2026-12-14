# Archived Architecture

> **Status: archived, mostly design.** This document describes what I planned for SceneCraft 2.0.
> As of 2026-12-14 the design was far ahead of the code. Only a few small, experimental pieces
> exist in the `dev/progress` branch, and none of them is a working 2.0. The code that actually
> shipped is the 1.x line (the NeoForge port of ReplayMod). I'm leaving the design here in case
> it's useful to someone, including future me.

## Why I stopped
SceneCraft started as a port, and a port is mostly a puzzle: make old code work on a new version.
I enjoy that. The 2.0 plan was something else entirely. It was a rewrite from scratch, and the
goal had grown into a full editor, with a timeline, keyframes, previews and panels.

That's where it fell apart for me:

- **I can't design GUIs.** I tried. I don't have the eye for layout, and the editor was mostly GUI.
  The recording and seeking parts below were fun to design. The part that sits on top of them
  is the part I kept avoiding.
- **Feature and quality-of-life mods aren't my thing.** Writing that kind of code felt like pushing
  a boulder uphill. What I actually enjoy, and am better at, is optimization work like
  multithreading and data layout.
- **An unfinished project was draining the rest of my work.** Every time I got excited about an
  optimization idea, I remembered SceneCraft was sitting there, half-promised. Keeping it open
  was costing me more than closing it.

So I'm closing it on purpose rather than letting it quietly rot. Nobody did anything wrong here,
and nobody is owed anything. I just picked a direction that fits me better.

The design below is the part I'm proud of. If you like this kind of problem (recording a world
efficiently, seeking through it cheaply, keeping files readable across Minecraft versions),
please take it and run with it.

## What SceneCraft was
SceneCraft 1.x is a fork of ReplayMod ported to NeoForge (targeting Minecraft 26.3 at the time).
It records and replays gameplay and lets you render videos from the replay. It reached 800+
downloads, and I'm grateful to everyone who used it. 1.x stays available as-is, but it won't
receive fixes or new Minecraft versions.

## The 2.0
The plan was a clean rewrite with no code copied from ReplayMod or anywhere else. Two reasons:
I wanted the project to stand independently, and I wanted to learn how to write this kind of
complex code myself.

**Scope, as it ended up:**

- Video creation with a replay file as the source.
- A regular editor in 2.0: fairly complete, but not the full vision.
- A camera entity that tracks keyframes, with modes such as straight, static, dynamic and a
  slight perspective sway. This was meant to be my own system rather than borrowed code.

**Deliberately out of scope:**

- Player-movement animation in the style of Mine-imator. Other mods can do this better.
- Advanced editing such as 3D objects and film-production-level tools. Maybe later, if ever.
- Compatibility with `.mcpr` and `.flashback` files.

I also planned to follow Minecraft snapshots step by step instead of jumping between big versions.

## Recording: world state, not packets
ReplayMod-style tools record the network packets the client receives. I decided against that.
Hand-written packet parsers are expensive to maintain every time Minecraft changes, and they can
silently hide wrong packets.

Instead, 2.0 would record the **world state** through thin mixins:

- An **initial snapshot** of the tracked state, followed by **diffs** over time.
- Only state that I explicitly decided to track gets recorded.
- The mixins stay as small as possible, so version updates stay cheap.

## File format: SBF and SCRF
Two layers, kept separate on purpose.

**SBF** is a blind binary container. It doesn't know what is inside it. I intended to reuse it
later for project files (planned name: SCPF).

**SCRF** is the replay format, with replay semantics built on top of SBF.
Decisions I had settled on:

- **1-second records**, each with its own **CRC**, so corruption stays local.
- A **footer index** instead of rewriting the header afterwards. This keeps writes append-only
  and cheap.
- A **writer thread** that flushes to disk asynchronously, so recording doesn't hitch the game.
- Metadata includes the **Minecraft version**, and times are stored as `long`.
- **Light is stored as received** and not recomputed.
- **Open-ended data is stored as NBT, verbatim.** I don't try to model what I can't predict.
- A **format version**, starting at 1.0.
- **Version upgrades happen in memory** through a chain of upgraders. If someone wants an upgraded
  file on disk, they ask for it explicitly and get a copy. The original is never touched.

## Seeking
Seeking in a replay should be cheap in both directions, so the design was:

- Store state as a series of **diffs in 5-minute segments**.
- **Merge segments 4-to-1 in levels**, like a tree, so a long seek touches few segments.
- Merged diffs are only a **cache**. They can always be rebuilt from the base segments, so they
  can be thrown away safely.
- A seek is a **diff between two state maps**. Seeking forward and backward uses the same
  operation, with no special case for rewinding.

This was meant to replace the old Quick Mode and the old marker-based cut editor.

## Cleanups I'd already started
Small things done or begun in the 1.x code while preparing for the rewrite:

- Replace the inherited I18n layer with vanilla's I18n.
- Simplify NBT handling by using `FriendlyByteBuf`.

I had also decided to delete the inherited hand-written packet parsers entirely.

## Open questions I never answered
These are the real gaps. If you pick this up, start here.

1. **Which state is tracked?** I had no final list. Everything else depends on it.
2. **Where do diffs live?** In the same file, a sidecar, or a cache directory.
3. **What is the exact rendering path** from recorded state to a rendered frame?
4. **Is the version stored the protocol version or the data version?** They behave differently.
5. **License for 2.0.** I was torn between MIT and LGPL-3.0 (and had looked at LGPL-2.1). It came
   down to maximum freedom versus preventing closed-source forks. I never decided.

## Ideas for later
- **3.0:** remove the need to install ffmpeg yourself. On first launch, detect the OS and download
  a Java-native ffmpeg.
- Moving accessors and invokers to an Access Transformer, once the project was stable enough
  to justify it.

## If you want to continue
- This repo is archived and read-only. Please **fork it**. I can't take pull requests here.
- Check the `LICENSE` file for the terms that apply to the 1.x code inherited from ReplayMod.
  Any new code you write from scratch is yours to license.
- If you start the rewrite, I'd begin with the recording and seeking core and leave the editor
  for last. That's the order that would have made sense for me too, if I'd had the stomach for
  the editor.

Thanks for reading, and thanks for using SceneCraft.

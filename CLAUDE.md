# FTB Library 1.7.10 port: context for whoever works here

Port of FTB Library (upstream branch `dev`, MC 26.1.2) to Forge 1.7.10, base of the FTB Teams and FTB Chunks ports
(Akashiic/FTB-Teams, Akashiic/FTB-Chunks), for **private tests** in the TEOF modpack (upstream is All Rights
Reserved). Read `docs/PORT-1.7.10.md` first: build, the `src/upstream` staging layout and the modern type table.

* Work on the session branch, PR into `1.7.10`; no force-push.
* `./gradlew spotlessApply build`, then `scripts/check-jvmdg-stubs.sh`.
* Keep upstream names, structure and behaviour; change only what 1.7.10 forces, and say why in a comment when it is
  not obvious.
* The real client is the TEOF modpack (216 mods, Java 8, LWJGL 2, Angelica). What is not verified in game is written
  as "to be checked" in the docs.

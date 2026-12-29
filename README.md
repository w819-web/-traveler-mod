# 旅人の工房 (Traveler's Workshop)

**遺跡を巡り、古代の鉱石と鍛冶型を集め、自分だけの装備を作る冒険・探索系Minecraft Modです。**

旅の途中で見つかる遺跡を探索し、古代の鉱石を集めて古代合金へ加工し、専用の道具や防具を作りましょう。旅を支える手持ちランタンやキャンプキットも追加します。

**Traveler's Workshop** is an exploration-focused Minecraft mod about discovering ruins, collecting ancient ores and smithing templates, and crafting equipment for your adventures. Explore different structures, process ancient materials into gear, and use travel utilities to support your journey.

## 主な追加要素 / Features

- **9種類の構造物 / Nine structures:** 埋没した神殿 (Buried Temple)、崖の監視塔 (Cliff Watchtower)、森の祭壇 (Forest Altar)、凍結した前哨基地 (Frozen Outpost)、苔むした神殿 (Mossy Temple)、廃坑 (Old Mine)、崩壊した砦 (Ruined Fort)、水没した遺跡 (Sunken Ruins)、地下鍛冶場 (Underground Forge)。
- **古代の鉱石 / Ancient ores:** 古代の鉱石と深層岩の古代鉱石。
- **古代合金の装備 / Ancient Alloy gear:** 古代合金、剣・斧・ツルハシ・シャベル・クワ、ヘルメット・チェストプレート・レギンス・ブーツ。
- **鍛冶型 / Smithing templates:** 古代合金装備の製作に関係する専用テンプレート。
- **旅の道具 / Travel utilities:** 手持ち中に周囲を照らすハンドランタン、ベッドと火のついた焚き火を設置するキャンプキット。
- **遺跡の地図 / Explorer maps:** 製図家との取引で遺跡を探す地図を入手できます。

## 対応環境 / Compatibility

- Minecraft Java Edition **1.21.1**
- NeoForge **21.1.x** (project configuration: 21.1.77)
- Java **21**

## 導入方法 / Installation

1. Minecraft 1.21.1 と NeoForge 21.1.x をインストールします。
2. ModのJARファイルを `mods` フォルダに入れます。
3. NeoForgeプロファイルでゲームを起動します。

1. Install Minecraft 1.21.1 and NeoForge 21.1.x.
2. Put the mod JAR in your `mods` folder.
3. Launch the game using the NeoForge profile.

## ソースからのビルド / Build from source

Java 21 JDKを用意し、プロジェクトのルートディレクトリで実行してください。

```bash
./gradlew build
```

Windows:

```bat
gradlew.bat build
```

The build output is normally generated in `build/libs/`.

## プロジェクト構成 / Project layout

- `src/main/java/` — Javaソースコード / Java source code
- `src/main/resources/` — Modメタデータ、テクスチャ、モデル、レシピ、タグ、ワールド生成データ / Metadata, textures, models, recipes, tags, and world-generation data
- `build.gradle`, `settings.gradle`, `gradle.properties` — ビルド設定 / Build configuration

## 開発状況 / Development status

このREADMEは公開リポジトリに含まれるプロジェクト内容を基準にしています。ゲーム内での動作確認ができていない機能や環境について、動作を保証するものではありません。

This README describes the project files published in this repository. Features and environments that have not been tested in-game are not guaranteed.

## ライセンス / License

ModメタデータではMITライセンスが指定されています。再配布前に、リポジトリ内にライセンス本文が含まれていることを確認してください。

The mod metadata declares the MIT license. Ensure the full license text is included in the repository before redistribution.

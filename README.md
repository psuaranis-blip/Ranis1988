# Побег Колобка v2.2 (Рисованные акварельные персонажи + Фоны + Анимация)

В `KolobokEscape_Android_Project_v6.zip`:
- Полностью убраны плоские векторные иконки (`ic_*.xml`).
- В `app/src/main/res/drawable-nodpi/` вшиты:
  - 6 акварельных фонов уровней: `bg_menu.jpg`, `bg_prologue.jpg`, `bg_village.jpg`, `bg_forest.jpg`, `bg_swamp.jpg`, `bg_sunset.jpg`
  - 11 рисованных акварельных PNG-спрайтов персонажей и препятствий: `spr_kolobok.png`, `spr_pig.png`, `spr_hay.png`, `spr_pit.png`, `spr_hare.png`, `spr_wolf.png`, `spr_bear.png`, `spr_fox.png`, `spr_frog.png`, `spr_hummock.png`, `spr_yaga.png`.
- В `GameScreen.kt` добавлена анимация персонажей:
  - Колобок вращается, пружинит при движении, сжимается при качении и покачивается в главном меню.
  - Заяц и лягушка прыгают; Баба Яга парит по синусоиде; волк, медведь, лиса и свинья покачиваются при ходьбе.
- Сохранён деревянный интерфейс, 25 уровней, головоломки, `SoundEngine.kt` на `AudioTrack` и `.github/workflows/build.yml` для сборки APK через GitHub Actions без ПК.

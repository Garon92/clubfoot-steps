package app.clubfootsteps.ui.theme

import androidx.compose.ui.graphics.drawscope.DrawScope
import app.clubfootsteps.data.ColorPalette

/**
 * The theme's wallpaper over the whole drawing area, by day or at night ([dark]), [scale] times its
 * normal size (the gallery draws it smaller). The scenes are in NatureWallpapers.kt, SkyWaterWallpapers.kt,
 * AnimalWallpapers.kt, PatternWallpapers.kt and SimpleWallpapers.kt.
 */
internal fun DrawScope.drawWallpaper(palette: ColorPalette, dark: Boolean, scale: Float = 1f) {
    val s = Scene(dark, density * scale, size.width, size.height, seed = 7919 * palette.ordinal + 17)
    when (palette) {
        ColorPalette.FOREST -> forestScene(s)
        ColorPalette.MINT -> mintScene(s)
        ColorPalette.OCEAN -> oceanScene(s)
        ColorPalette.LAVENDER -> lavenderScene(s)
        ColorPalette.RASPBERRY -> raspberryScene(s)
        ColorPalette.SAGE -> sageScene(s)
        ColorPalette.TURQUOISE -> turquoiseScene(s)
        ColorPalette.BLUEBERRY -> blueberryScene(s)
        ColorPalette.PLUM -> plumScene(s)
        ColorPalette.FUCHSIA -> fuchsiaScene(s)
        ColorPalette.GRAPHITE -> graphiteScene(s)
        ColorPalette.EMERALD -> emeraldScene(s)
        ColorPalette.LITTLE_FEET -> littleFeetScene(s)
        ColorPalette.HEARTS -> heartsScene(s)
        ColorPalette.STARS -> starsScene(s)
        ColorPalette.NIGHT_SKY -> nightSkyScene(s)
        ColorPalette.CLOUDS -> cloudsScene(s)
        ColorPalette.BALLOONS -> balloonsScene(s)
        ColorPalette.RAINBOW -> rainbowScene(s)
        ColorPalette.BUTTERFLIES -> butterfliesScene(s)
        ColorPalette.FLOWERS -> flowersScene(s)
        ColorPalette.TEDDY_BEARS -> teddyBearsScene(s)
        ColorPalette.BUNNIES -> bunniesScene(s)
        ColorPalette.KITTENS -> kittensScene(s)
        ColorPalette.DUCKS -> ducksScene(s)
        ColorPalette.FISH -> fishScene(s)
        ColorPalette.BIRDS -> birdsScene(s)
        ColorPalette.PAWS -> pawsScene(s)
        ColorPalette.SUNSHINE -> sunshineScene(s)
        ColorPalette.RAINDROPS -> raindropsScene(s)
        ColorPalette.SNOWFLAKES -> snowflakesScene(s)
        ColorPalette.SPARKLES -> sparklesScene(s)
        ColorPalette.CONFETTI -> confettiScene(s)
        ColorPalette.BUBBLES -> bubblesScene(s)
        ColorPalette.POLKA_DOTS -> polkaDotsScene(s)
        ColorPalette.LEAVES -> leavesScene(s)
        ColorPalette.TREES -> treesScene(s)
        ColorPalette.MUSHROOMS -> mushroomsScene(s)
        ColorPalette.CHERRIES -> cherryScene(s)
        ColorPalette.APPLES -> appleScene(s)
        ColorPalette.CROWNS -> crownsScene(s)
        ColorPalette.SAILBOATS -> sailboatScene(s)
        ColorPalette.SAILOR -> sailorScene(s)
        ColorPalette.WAVES -> wavesScene(s)
        ColorPalette.ZIGZAG -> zigzagScene(s)
        ColorPalette.STRIPES -> stripesScene(s)
        ColorPalette.GINGHAM -> ginghamScene(s)
        ColorPalette.TRIANGLES -> trianglesScene(s)
        ColorPalette.DIAMONDS -> diamondsScene(s)
        ColorPalette.HONEYCOMB -> honeycombScene(s)
        ColorPalette.CHRISTMAS -> christmasScene(s)
        ColorPalette.GINGERBREAD -> gingerbreadScene(s)
        ColorPalette.SNOWMEN -> snowmenScene(s)
        ColorPalette.EASTER -> easterScene(s)
        ColorPalette.PUSSY_WILLOW -> pussyWillowScene(s)
        ColorPalette.TULIPS -> tulipsScene(s)
        ColorPalette.PUMPKINS -> pumpkinsScene(s)
        ColorPalette.BOHO -> bohoScene(s)
        ColorPalette.MOUNTAINS -> mountainsScene(s)
        ColorPalette.SPACE -> spaceScene(s)
        ColorPalette.WHALES -> whalesScene(s)
        ColorPalette.DANDELIONS -> dandelionsScene(s)
        ColorPalette.CACTI -> cactiScene(s)
        ColorPalette.LEMONS -> lemonsScene(s)
        ColorPalette.FOXES -> foxesScene(s)
    }
}

/** Whether the wallpaper is dark even in the light theme (the night sky): the status bar's icons go light. */
internal val ColorPalette.darkWallpaper: Boolean get() = this == ColorPalette.NIGHT_SKY

package pkg.virdin.window

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.fletchmckee.liquid.LiquidState
import io.github.fletchmckee.liquid.liquid
import pkg.virdin.window.models.VirdinWindowConfig

@Composable
fun VirdinTitleBar(
    modifier: Modifier = Modifier,
    config: VirdinWindowConfig,
    liquidState: LiquidState,
    content: @Composable RowScope.()->Unit = {}
){
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 80.dp)
            .background(
                color = Color(config.titleBarColor).copy(alpha = config.titleBarTransparency),
                shape = RoundedCornerShape(
                    topEnd = config.windowTopEndRoundness.dp,
                    topStart = config.windowTopStartRoundness.dp,
                    bottomStart = 0.dp, bottomEnd = 0.dp
                )
            )
            .border(
                width = 2.dp,
                color = Color(config.titleBarColor).copy(alpha = 0f),
                shape = RoundedCornerShape(
                    topEnd = config.windowTopEndRoundness.dp,
                    topStart = config.windowTopStartRoundness.dp,
                    bottomStart = 0.dp, bottomEnd = 0.dp
                )
            )
            .liquid(liquidState) {
                frost      = 18.dp
                shape      = RoundedCornerShape(
                    topEnd = config.windowTopEndRoundness.dp,
                    topStart = config.windowTopStartRoundness.dp,
                    bottomStart = 0.dp, bottomEnd = 0.dp
                )
                refraction = 0.35f
                curve      = 0.4f
                edge       = 0.0f
                //tint       = Color(config.titleBarColor).copy(alpha = config.titleBarTransparency)
                saturation = 1.2f
                dispersion = 0.15f
            }
            .padding(horizontal = 34.dp),
        verticalAlignment = Alignment.CenterVertically
    ){
        content.invoke(this)
    }
}
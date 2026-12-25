// App page: 로그인·홈·검사 허브·21개 검사 시작/진행/결과·내 리포트·검사 기록 비교
package com.lovematchai

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * Native, original 240x240 vector art master. Each assessment has its own
 * closed silhouette, translucent depth facets, Bézier linework and highlights.
 * These shapes are illustrations only: dots, orbit angles and contours encode no test scores.
 */
internal data class SignatureArtworkSpec(
    val art:String, val bodies:List<String>,val facets:List<String>,val traces:List<String>,
    val nodes:List<Pair<Int,Int>>,val orbitTilt:Float
)

private fun master(art:String,body:String,facets:List<String>,traces:List<String>,
    nodes:List<Pair<Int,Int>>,tilt:Float,extraBodies:List<String> = emptyList()) =
    SignatureArtworkSpec(art,listOf(body)+extraBodies,facets,traces,nodes,tilt)

/** Design assets keyed by the same stable 21 assessment artwork identifiers. */
internal object SignatureArtworkCatalog {
    val entries:Map<String,SignatureArtworkSpec> = listOf(
        master("nbti",
            "M 101 208 L 101 183 C 101 173 95 168 85 168 L 64 168 C 55 168 50 161 53 153 L 56 144 L 47 138 Q 41 133 48 127 L 61 113 C 67 105 64 96 67 86 C 78 51 113 29 151 43 C 186 55 205 84 202 115 C 199 143 178 156 166 174 Q 157 189 163 208 Z",
            listOf("M 82 89 L 114 58 L 145 79 L 121 112 Z","M 145 79 L 176 101 L 154 132 L 121 112 Z","M 121 112 L 154 132 L 146 164 L 110 142 Z"),
            listOf("M 82 89 L 114 58 L 145 79 L 176 101 L 154 132 L 146 164 L 110 142 L 82 89","M 114 58 L 121 112 L 154 132 M 82 89 L 121 112 L 145 79 L 154 132 M 121 112 L 110 142","M 76 82 C 85 61 101 50 123 46"),
            listOf(82 to 89,114 to 58,145 to 79,176 to 101,121 to 112,154 to 132,110 to 142,146 to 164),-19f),
        master("adhd",
            "M 109 48 C 96 33 72 40 66 58 C 43 55 35 77 46 94 C 31 109 39 135 57 142 C 49 164 71 184 93 176 C 106 193 132 194 143 176 C 167 189 189 170 183 150 C 205 139 209 113 192 100 C 204 78 190 57 171 58 C 164 36 141 31 126 48 Z",
            listOf("M 120 53 L 89 110 L 121 110 L 111 180 L 162 98 L 129 98 L 145 53 Z","M 52 101 C 61 82 85 81 99 98 L 86 122 L 61 133 Z"),
            listOf("M 83 57 C 73 72 82 87 96 93 M 52 100 C 62 89 81 90 87 105 M 65 152 C 77 138 90 139 101 155 M 168 62 C 178 76 167 93 153 98 M 187 121 C 176 109 160 114 154 127 M 174 150 C 156 145 149 159 143 171"),
            listOf(83 to 57,52 to 100,65 to 152,168 to 62,187 to 121,174 to 150),16f),
        master("psych",
            "M 120 38 C 145 54 171 61 190 69 L 185 125 C 180 160 155 186 120 203 C 85 186 60 160 55 125 L 50 69 C 69 61 95 54 120 38 Z",
            listOf("M 120 54 L 177 78 L 172 120 L 120 140 Z","M 120 54 L 63 78 L 68 120 L 120 140 Z","M 68 120 L 120 140 L 120 186 C 96 171 78 151 68 120 Z"),
            listOf("M 120 55 L 120 186 M 72 97 Q 91 80 107 97 M 133 97 Q 149 80 168 97 M 82 125 Q 97 137 109 125 M 131 125 Q 143 137 158 125 M 104 159 Q 120 150 136 159"),
            listOf(72 to 97,107 to 97,133 to 97,168 to 97,120 to 140),-12f),
        master("mood",
            "M 58 142 C 34 133 34 105 55 94 C 56 71 73 55 96 61 C 105 37 137 35 152 60 C 177 51 194 69 193 93 C 216 103 213 131 190 142 Z",
            listOf("M 57 105 C 72 78 91 74 109 87 C 122 62 151 65 173 88 L 187 124 C 142 116 96 139 57 105 Z","M 79 151 C 70 167 65 175 75 182 C 88 193 99 177 91 162 Z","M 125 151 C 117 166 111 177 122 185 C 134 194 145 179 137 164 Z","M 171 151 C 163 167 157 177 168 185 C 180 194 190 179 182 164 Z"),
            listOf("M 59 119 Q 91 92 118 112 T 187 109 M 96 68 Q 115 82 129 69 M 55 143 L 190 143"),
            listOf(55 to 94,96 to 61,152 to 60,188 to 126,75 to 182,122 to 185,168 to 185),14f),
        master("anxiety",
            "M 120 40 C 164 40 201 73 201 120 C 201 166 164 200 120 200 C 76 200 39 166 39 120 C 39 73 76 40 120 40 Z",
            listOf("M 54 121 Q 78 67 120 66 Q 162 67 186 121 Q 162 174 120 174 Q 78 174 54 121 Z"),
            listOf("M 51 121 L 80 121 L 94 89 L 112 155 L 132 79 L 149 131 L 166 111 L 189 111","M 103 51 A 72 72 0 0 1 190 101 M 49 136 A 72 72 0 0 0 133 188"),
            listOf(80 to 121,94 to 89,112 to 155,132 to 79,149 to 131,166 to 111),-27f),
        master("loop",
            "M 120 99 C 86 49 36 62 35 112 C 34 161 83 180 119 135 C 154 181 204 161 205 113 C 206 64 157 50 120 99 Z",
            listOf("M 104 116 C 72 79 52 89 51 117 C 51 143 75 150 104 116 Z","M 136 116 C 165 79 188 89 189 117 C 189 143 165 150 136 116 Z"),
            listOf("M 51 116 C 70 76 93 107 120 135 C 149 167 180 161 194 135 M 46 137 C 69 177 96 148 120 116 C 145 84 175 70 192 100","M 171 77 L 192 100 L 174 105 M 63 163 L 47 137 L 69 136"),
            listOf(51 to 116,104 to 116,136 to 116,189 to 117,192 to 100,47 to 137),21f),
        master("social",
            "M 75 53 A 25 25 0 1 1 75 103 A 25 25 0 1 1 75 53 Z",
            listOf("M 36 164 C 38 131 55 115 75 115 C 95 115 112 131 114 164 Z","M 126 164 C 128 131 145 115 165 115 C 185 115 202 131 204 164 Z"),
            listOf("M 37 166 Q 120 195 203 166 M 75 108 L 120 139 L 165 108 M 120 139 L 120 180 M 89 63 Q 120 45 151 63"),
            listOf(75 to 78,165 to 78,120 to 139,120 to 180),-12f,
            listOf("M 165 53 A 25 25 0 1 1 165 103 A 25 25 0 1 1 165 53 Z")),
        master("attachment",
            "M 120 70 C 92 32 42 43 37 86 C 32 121 69 157 120 194 C 171 157 208 121 203 86 C 198 43 148 32 120 70 Z",
            listOf("M 120 84 C 98 58 61 63 58 90 C 54 116 86 142 120 167 Z","M 120 84 C 142 58 179 63 182 90 C 186 116 154 142 120 167 Z"),
            listOf("M 91 90 C 71 65 46 87 64 117 C 78 137 106 135 120 110 C 134 85 162 83 177 104 C 194 134 169 156 149 134 M 120 72 L 120 167"),
            listOf(91 to 90,64 to 117,120 to 110,177 to 104,149 to 134),24f),
        master("esteem",
            "M 120 37 L 175 66 L 198 116 L 166 169 L 120 204 L 74 169 L 42 116 L 65 66 Z",
            listOf("M 120 37 L 120 91 L 65 66 Z","M 120 91 L 198 116 L 175 66 Z","M 120 91 L 166 169 L 198 116 Z","M 120 91 L 120 204 L 74 169 Z","M 42 116 L 65 66 L 120 91 Z"),
            listOf("M 120 37 L 120 91 L 198 116 M 120 91 L 166 169 L 120 204 M 120 91 L 74 169 L 42 116 L 120 91 M 65 66 L 175 66 M 74 169 L 166 169"),
            listOf(120 to 37,65 to 66,175 to 66,120 to 91,42 to 116,198 to 116,120 to 204),-18f),
        master("stress",
            "M 120 38 L 199 166 L 120 205 L 41 166 Z",
            listOf("M 120 38 L 120 141 L 41 166 Z","M 120 38 L 199 166 L 120 141 Z","M 41 166 L 120 141 L 199 166 L 120 205 Z"),
            listOf("M 57 140 L 120 111 L 184 140 M 75 110 L 120 86 L 166 110 M 95 78 L 120 64 L 145 78 M 41 166 L 120 141 L 199 166 M 120 141 L 120 205"),
            listOf(120 to 38,120 to 86,75 to 110,166 to 110,120 to 141,41 to 166,199 to 166),17f),
        master("burnout",
            "M 64 69 Q 52 69 52 82 L 52 164 Q 52 177 64 177 L 176 177 Q 189 177 189 164 L 189 82 Q 189 69 176 69 Z",
            listOf("M 189 102 L 200 102 Q 207 102 207 110 L 207 137 Q 207 145 200 145 L 189 145 Z",
                "M 66 82 L 177 82 L 177 112 L 66 112 Z","M 68 122 L 98 122 L 98 162 L 68 162 Z"),
            listOf("M 65 119 L 177 119 M 106 128 L 106 159 M 143 128 L 143 159",
                "M 83 51 Q 120 17 157 51 M 120 35 L 120 51 M 93 43 L 101 58 M 147 43 L 139 58"),
            listOf(83 to 51,120 to 35,157 to 51,68 to 122,98 to 162),-14f),
        master("sleep",
            "M 149 39 C 99 34 54 69 51 117 C 48 167 87 203 135 199 C 162 197 185 183 196 162 C 151 179 101 156 101 110 C 101 78 122 52 149 39 Z",
            listOf("M 72 83 C 52 135 87 181 138 180 Q 165 178 184 170 C 144 203 94 202 67 165 Q 43 128 72 83 Z"),
            listOf("M 74 87 C 62 132 86 174 126 181 M 174 49 L 180 64 L 195 70 L 180 76 L 174 91 L 168 76 L 153 70 L 168 64 Z M 195 106 L 200 115 L 209 120 L 200 125 L 195 134 L 190 125 L 181 120 L 190 115 Z"),
            listOf(174 to 70,195 to 120,149 to 39,135 to 199),-23f),
        master("drink",
            "M 65 42 L 175 42 L 161 104 C 155 132 140 143 125 148 L 125 185 L 154 185 L 154 197 L 86 197 L 86 185 L 115 185 L 115 148 C 100 143 85 132 79 104 Z",
            listOf("M 78 77 Q 120 90 162 77 L 154 104 C 149 128 136 139 120 141 C 104 139 91 128 86 104 Z",
                "M 88 53 L 108 53 L 101 99 Q 97 114 106 128 C 88 114 84 82 88 53 Z"),
            listOf("M 78 77 Q 120 90 162 77 M 101 111 Q 120 133 143 109 M 120 148 L 120 190 M 65 42 L 175 42"),
            listOf(78 to 77,162 to 77,120 to 141,120 to 190),14f),
        master("food",
            "M 129 42 C 176 42 208 77 208 120 C 208 164 176 198 129 198 C 82 198 50 164 50 120 C 50 77 82 42 129 42 Z",
            listOf("M 129 68 C 160 68 182 91 182 120 C 182 149 160 172 129 172 C 98 172 76 149 76 120 C 76 91 98 68 129 68 Z",
                "M 110 144 C 98 118 119 94 157 92 C 157 125 139 146 110 144 Z"),
            listOf("M 110 144 Q 138 119 157 92 M 124 128 L 116 112 M 139 113 L 153 115 M 32 58 L 32 180 M 26 58 L 26 90 M 38 58 L 38 90 M 26 90 Q 32 106 38 90"),
            listOf(129 to 68,157 to 92,110 to 144,129 to 172),-16f),
        master("panic",
            "M 120 38 C 165 38 202 75 202 120 C 202 165 165 202 120 202 C 75 202 38 165 38 120 C 38 75 75 38 120 38 Z",
            listOf("M 120 64 L 177 120 L 120 176 L 63 120 Z","M 120 90 L 150 120 L 120 150 L 90 120 Z"),
            listOf("M 44 120 L 76 120 L 91 103 L 108 139 L 129 82 L 149 126 L 163 114 L 196 114 M 120 64 L 177 120 L 120 176 L 63 120 Z",
                "M 120 48 A 72 72 0 0 1 192 120 M 120 192 A 72 72 0 0 1 48 120"),
            listOf(76 to 120,91 to 103,108 to 139,129 to 82,149 to 126,163 to 114),26f),
        master("trauma",
            "M 120 40 L 183 68 L 177 135 C 169 165 148 187 120 202 C 92 187 71 165 63 135 L 57 68 Z",
            listOf("M 120 40 L 109 91 L 133 121 L 114 160 L 120 202 C 93 187 71 165 63 135 L 57 68 Z",
                "M 120 40 L 183 68 L 177 135 C 169 165 148 187 120 202 L 114 160 L 133 121 L 109 91 Z"),
            listOf("M 120 40 L 109 91 L 133 121 L 114 160 L 120 202 M 104 82 L 115 90 M 116 104 L 128 98 M 125 133 L 137 138 M 109 153 L 121 159",
                "M 72 79 L 80 128 C 86 153 100 168 112 178 M 168 79 L 160 128"),
            listOf(109 to 91,133 to 121,114 to 160,120 to 40,120 to 202),-20f),
        master("bipolar",
            "M 120 38 C 165 38 202 75 202 120 C 202 165 165 202 120 202 C 75 202 38 165 38 120 C 38 75 75 38 120 38 Z",
            listOf("M 120 38 A 82 82 0 0 1 120 202 C 74 170 73 144 120 120 C 166 96 166 70 120 38 Z",
                "M 120 38 A 82 82 0 0 0 120 202 C 74 170 73 144 120 120 C 166 96 166 70 120 38 Z",
                "M 145 67 A 17 17 0 1 1 145 101 A 17 17 0 1 1 145 67 Z","M 93 141 C 68 142 69 171 91 174 Q 109 176 117 158 C 100 165 86 154 93 141 Z"),
            listOf("M 120 38 C 166 70 166 96 120 120 C 73 144 74 170 120 202 M 145 58 L 145 48 M 165 65 L 172 58 M 171 84 L 182 84 M 126 64 L 119 57"),
            listOf(145 to 84,120 to 120,93 to 159,120 to 38,120 to 202),18f),
        master("bpd",
            "M 120 43 L 182 70 L 197 134 L 159 188 L 81 188 L 43 134 L 58 70 Z",
            listOf("M 120 43 L 120 111 L 58 70 Z","M 120 111 L 43 134 L 81 188 L 120 157 Z",
                "M 120 43 L 182 70 L 120 111 Z","M 120 111 L 197 134 L 159 188 L 120 157 Z"),
            listOf("M 58 70 L 120 111 L 182 70 M 43 134 L 120 111 L 197 134 M 81 188 L 120 157 L 159 188 M 120 111 L 120 157 M 74 104 Q 97 83 120 111 Q 143 83 166 104"),
            listOf(58 to 70,182 to 70,120 to 111,43 to 134,197 to 134,120 to 157),-13f),
        master("expression",
            "M 53 50 Q 40 50 40 64 L 40 139 Q 40 153 53 153 L 72 153 L 64 183 L 108 153 L 187 153 Q 200 153 200 139 L 200 64 Q 200 50 187 50 Z",
            listOf("M 53 64 L 187 64 L 187 93 L 53 93 Z","M 65 117 Q 88 84 109 117 T 153 117 T 180 117 L 180 136 L 65 136 Z"),
            listOf("M 59 110 Q 77 110 85 88 T 111 115 T 139 101 T 165 112 L 181 112 M 53 153 L 72 153 L 64 183 L 108 153"),
            listOf(59 to 110,85 to 88,111 to 115,139 to 101,165 to 112,181 to 112),19f),
        master("empathy",
            "M 94 57 C 73 34 39 41 35 74 C 31 106 66 131 94 153 C 122 131 157 106 153 74 C 149 41 115 34 94 57 Z",
            listOf("M 94 69 C 75 52 52 52 50 78 C 48 101 77 123 94 136 Z",
                "M 94 69 C 113 52 136 52 138 78 C 140 101 111 123 94 136 Z"),
            traces=listOf("M 48 84 Q 72 70 94 94 L 116 74 M 94 153 L 139 176 M 124 127 Q 149 146 180 119"),
            nodes=listOf(48 to 84,94 to 94,116 to 74,139 to 176,180 to 119),tilt=-24f,
            extraBodies=listOf("M 154 100 C 133 79 103 87 100 115 C 97 144 128 167 154 187 C 180 167 211 144 208 115 C 205 87 175 79 154 100 Z")),
        master("sensory",
            "M 111 42 C 79 40 56 63 57 97 C 58 128 84 140 88 162 C 92 185 107 199 124 197 C 143 195 151 183 148 165 C 145 149 151 140 163 126 C 184 101 177 64 153 50 C 140 42 125 40 111 42 Z",
            listOf("M 112 60 C 86 58 74 79 78 100 C 82 121 102 130 107 151 C 113 174 131 174 132 158 C 133 141 144 129 154 113 Q 173 79 146 64 Z"),
            listOf("M 92 93 C 94 70 125 69 138 87 C 153 106 125 115 119 134 C 114 153 123 163 131 155",
                "M 169 74 Q 194 96 169 120 M 181 59 Q 222 97 181 135 M 192 44 Q 238 97 192 150"),
            listOf(92 to 93,138 to 87,119 to 134,169 to 74,181 to 59,192 to 44),25f)
    ).associateBy { it.art }
    fun get(art:String):SignatureArtworkSpec? = entries[art]
}

private fun vectorPath(data:String):Path = PathParser().parsePathString(data).toPath()

/**
 * Cached multipass renderer. It builds every path and gradient on layout/spec
 * change, not on recomposition or animation frames. Scale is uniform, so the
 * same master stays crisp from a card thumbnail to the full intro hero.
 */
@Composable
internal fun NeonSignatureArtwork(
    art:String, modifier:Modifier=Modifier, accent:Color=NeonAssessmentDesign.accent(art), compact:Boolean=false
) {
    val spec=SignatureArtworkCatalog.get(art)
    if(spec==null) { NeonSymbol(art,modifier,tint=accent); return }
    val n=NeonAssessmentDesign
    Box(modifier.drawWithCache {
        val w=size.width
        val h=size.height
        val u=min(w,h)
        if(u<=0f) return@drawWithCache onDrawBehind {}
        val screenCenter=Offset(w*.5f,h*.5f)
        val factor=u/(if(compact) 244f else 224f)
        val bodies=spec.bodies.map(::vectorPath)
        val facets=spec.facets.map(::vectorPath)
        val traces=spec.traces.map(::vectorPath)
        val backdrop=Brush.radialGradient(listOf(accent.copy(alpha=.19f),n.blue.copy(alpha=.065f),Color.Transparent),
            center=screenCenter,radius=u*.66f)
        val bodyFill=Brush.linearGradient(listOf(Color(0xFF204E77),Color(0xFF102C52),Color(0xFF071628)),
            start=Offset(46f,30f),end=Offset(184f,211f))
        val rim=Brush.linearGradient(listOf(Color(0xFFD9FBFF),accent,n.blue,n.violet),
            start=Offset(44f,39f),end=Offset(205f,192f))
        val facetFill=Brush.linearGradient(listOf(accent.copy(alpha=.42f),n.blue.copy(alpha=.10f),n.violet.copy(alpha=.30f)),
            start=Offset(54f,40f),end=Offset(190f,207f))
        val fine=Brush.linearGradient(listOf(n.ink.copy(alpha=.94f),accent.copy(alpha=.83f),n.violet.copy(alpha=.68f)),
            start=Offset(43f,60f),end=Offset(201f,176f))
        val orbitWidth=if(compact) u*.94f else w*.86f
        val orbitHeight=u*.43f
        val orbitOrigin=Offset(screenCenter.x-orbitWidth/2f,screenCenter.y-orbitHeight/2f+u*.04f)
        val orbitSize=Size(orbitWidth,orbitHeight)
        val orbitBrush=Brush.horizontalGradient(listOf(accent.copy(alpha=.78f),n.blue.copy(alpha=.12f),n.violet.copy(alpha=.68f)),
            startX=orbitOrigin.x,endX=orbitOrigin.x+orbitWidth)
        val glows=spec.nodes.map{(x,y)->val p=Offset(x.toFloat(),y.toFloat());p to Brush.radialGradient(listOf(accent.copy(alpha=.60f),Color.Transparent),p,9f)}
        val showFine=u>=48.dp.toPx()
        val orbitGlow=(if(compact) 1.5.dp else 3.5.dp).toPx()
        val orbitStroke=(if(compact) .65.dp else 1.15.dp).toPx()
        val fineOrbit=.8.dp.toPx()
        onDrawBehind {
            drawCircle(backdrop,u*.66f,screenCenter)
            rotate(spec.orbitTilt,screenCenter) {
                drawOval(accent.copy(alpha=.075f),orbitOrigin,orbitSize,style=Stroke(orbitGlow))
                drawOval(orbitBrush,orbitOrigin,orbitSize,style=Stroke(orbitStroke))
            }
            if(!compact) {
                rotate(-spec.orbitTilt*.80f,screenCenter) {
                    drawArc(orbitBrush,12f,225f,false,orbitOrigin,orbitSize,style=Stroke(fineOrbit,cap=StrokeCap.Round))
                }
                val r=u*.465f
                drawCircle(n.blue.copy(alpha=.12f),r,screenCenter,style=Stroke(fineOrbit))
                drawArc(accent.copy(alpha=.43f),-126f,57f,false,Offset(screenCenter.x-r,screenCenter.y-r),Size(r*2,r*2),
                    style=Stroke(orbitStroke,cap=StrokeCap.Round))
            }
            withTransform({
                translate(left=screenCenter.x-120f*factor,top=screenCenter.y-120f*factor)
                scale(scaleX=factor,scaleY=factor,pivot=Offset.Zero)
            }) {
                // Soft depth offset and multiple vector rim-light passes, no bitmap shadows.
                bodies.forEach{path->
                    translate(2.8f,4.5f){drawPath(path,Color(0xFF020A18),style=Stroke(7f,join=StrokeJoin.Round));drawPath(path,Color(0xFF071226))}
                    drawPath(path,accent.copy(alpha=.10f),style=Stroke(if(compact) 8f else 13f,join=StrokeJoin.Round))
                    drawPath(path,accent.copy(alpha=.19f),style=Stroke(5f,join=StrokeJoin.Round))
                    drawPath(path,bodyFill)
                    drawPath(path,rim,style=Stroke(if(compact) 3.25f else 2.5f,cap=StrokeCap.Round,join=StrokeJoin.Round))
                }
                facets.forEach { path ->
                    drawPath(path,facetFill)
                    drawPath(path,accent.copy(alpha=.45f),style=Stroke(1.1f,join=StrokeJoin.Round))
                }
                traces.forEach { path ->
                    if(!compact) drawPath(path,accent.copy(alpha=.13f),style=Stroke(5.4f,cap=StrokeCap.Round,join=StrokeJoin.Round))
                    drawPath(path,fine,style=Stroke(if(compact) 2.25f else 1.8f,cap=StrokeCap.Round,join=StrokeJoin.Round))
                }
                if(showFine) glows.forEachIndexed { i,(point,glow) ->
                    drawCircle(glow,if(compact) 5f else 9f,point)
                    drawCircle(if(i%3==0)n.ink else accent,if(compact) 2.5f else 2.8f,point)
                }
            }
        }
    })
}

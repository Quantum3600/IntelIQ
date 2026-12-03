package com.techbrains.inteliq.presentation.learn

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.techbrains.inteliq.presentation.theme.MasteryAmber
import com.techbrains.inteliq.presentation.theme.MasteryClay
import com.techbrains.inteliq.presentation.theme.MasteryMoss
import com.techbrains.inteliq.presentation.theme.MasteryOchre
import com.techbrains.inteliq.presentation.theme.MasteryPine

enum class LearnModuleStatus(val label: String) {
    MASTERED("Mastered"),
    SOLVED("Completed"),
    CURRENT("Active Quest"),
    AVAILABLE("Unlocked"),
    LOCKED("Locked")
}

enum class LearnModuleKind(val label: String) {
    LESSON("Concept Lesson"),
    PRACTICE("Guided Practice"),
    THEOREM("Core Theorem"),
    BONUS("Bonus Chest"),
    BOSS("Chapter Boss")
}

enum class MasteryBand(
    val label: String,
    val color: Color
) {
    NEEDS_ATTENTION("Needs Attention", MasteryClay),
    DEVELOPING("Developing", MasteryAmber),
    INTERMEDIATE("Intermediate", MasteryOchre),
    STRONG("Strong", MasteryMoss),
    MASTERED("Mastered", MasteryPine);

    companion object {
        fun fromScore(score: Float): MasteryBand = when {
            score < 0.30f -> NEEDS_ATTENTION
            score < 0.50f -> DEVELOPING
            score < 0.70f -> INTERMEDIATE
            score < 0.85f -> STRONG
            else -> MASTERED
        }
    }
}

enum class GuidebookTab(val label: String) {
    PDF("Guidebook PDF"),
    CHARTS("Mastery Charts")
}

@Immutable
data class LearnWorkedExampleStep(
    val stepNumber: Int,
    val title: String,
    val detail: String
)

@Immutable
data class LearnModuleNode(
    val id: String,
    val chapterId: String,
    val number: Int,
    val title: String,
    val shortTitle: String,
    val description: String,
    val kind: LearnModuleKind,
    val status: LearnModuleStatus,
    val masteryScore: Float, // 0f..1f from DKT model
    val stars: Int, // 0..3
    val maxStars: Int = 3,
    val xpReward: Int,
    val estimatedMinutes: Int,
    val skillName: String,
    val featuredQuestionId: String,
    val roadOffsetFraction: Float, // -1f (left) to +1f (right) for winding Duolingo path
    val conceptTitle: String,
    val conceptOverview: String,
    val formulaTitle: String,
    val formulaText: String,
    val workedExamplePrompt: String,
    val workedExampleSteps: List<LearnWorkedExampleStep>,
    val keyTakeaways: List<String>,
    val dktRecommendationReason: String? = null
) {
    val masteryBand: MasteryBand
        get() = MasteryBand.fromScore(masteryScore)

    val masteryPercent: Int
        get() = (masteryScore * 100).toInt().coerceIn(0, 100)

    val isInteractable: Boolean
        get() = status != LearnModuleStatus.LOCKED
}

@Immutable
data class LearnChapter(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val modules: List<LearnModuleNode>
) {
    val completedCount: Int
        get() = modules.count {
            it.status == LearnModuleStatus.MASTERED || it.status == LearnModuleStatus.SOLVED
        }

    val totalStars: Int
        get() = modules.sumOf { it.stars }

    val maxStars: Int
        get() = modules.sumOf { it.maxStars }

    val progress: Float
        get() = if (modules.isNotEmpty()) (completedCount.toFloat() / modules.size.toFloat()).coerceIn(0f, 1f) else 0f
}

@Immutable
data class LearnGuidebookSection(
    val chapterNumber: Int,
    val title: String,
    val summary: String,
    val keyFormula: String,
    val workedSample: String,
    val examTip: String
)

@Immutable
data class SkillChartPoint(
    val skillName: String,
    val masteryScore: Float,
    val weeklyDeltaPercent: Int,
    val attemptsCount: Int
) {
    val band: MasteryBand
        get() = MasteryBand.fromScore(masteryScore)
}

@Immutable
data class LearnCourseTrack(
    val courseId: String,
    val title: String,
    val shortLabel: String,
    val categoryId: String,
    val levelLabel: String,
    val description: String,
    val guidebookFileName: String,
    val accentColor: Color,
    val meshColors: List<Color>,
    val chapters: List<LearnChapter>,
    val guidebookSections: List<LearnGuidebookSection>,
    val skillCharts: List<SkillChartPoint>,
    val masteryTrendHistory: List<Float> // 0f..1f progression points across sessions
) {
    val allModules: List<LearnModuleNode>
        get() = chapters.flatMap { it.modules }

    val completedModulesCount: Int
        get() = allModules.count {
            it.status == LearnModuleStatus.MASTERED || it.status == LearnModuleStatus.SOLVED
        }

    val totalModulesCount: Int
        get() = allModules.size

    val progress: Float
        get() = if (totalModulesCount > 0) (completedModulesCount.toFloat() / totalModulesCount.toFloat()).coerceIn(0f, 1f) else 0f

    val progressPercent: Int
        get() = (progress * 100).toInt()

    val earnedStars: Int
        get() = allModules.sumOf { it.stars }

    val totalStars: Int
        get() = allModules.sumOf { it.maxStars }

    val currentActiveModule: LearnModuleNode?
        get() = allModules.firstOrNull { it.status == LearnModuleStatus.CURRENT }
            ?: allModules.firstOrNull { it.status == LearnModuleStatus.AVAILABLE }
            ?: allModules.lastOrNull { it.status != LearnModuleStatus.LOCKED }
            ?: allModules.firstOrNull()

    val averageMasteryPercent: Int
        get() {
            val active = allModules.filter { it.masteryScore > 0f }
            if (active.isEmpty()) return 0
            return ((active.sumOf { it.masteryScore.toDouble() } / active.size) * 100).toInt()
        }
}

object LearnSeedData {

    val tracks: List<LearnCourseTrack> = listOf(
        buildAlgebraTrack(),
        buildProbabilityTrack(),
        buildGeometryTrack(),
        buildCalculusTrack()
    )

    private fun buildAlgebraTrack(): LearnCourseTrack {
        val accent = Color(0xFF8B5CF6)
        val ch1 = LearnChapter(
            id = "alg_ch1",
            number = 1,
            title = "Foundations of Linear Equations",
            subtitle = "Balance operations, inverse steps & isolating variables",
            accentColor = Color(0xFF10B981),
            modules = listOf(
                LearnModuleNode(
                    id = "alg_m1",
                    chapterId = "alg_ch1",
                    number = 1,
                    title = "One-Step Balance & Inverse Ops",
                    shortTitle = "Inverse Ops",
                    description = "Build intuition for preserving equality when adding, subtracting, multiplying, or dividing both sides.",
                    kind = LearnModuleKind.LESSON,
                    status = LearnModuleStatus.MASTERED,
                    masteryScore = 0.92f,
                    stars = 3,
                    xpReward = 25,
                    estimatedMinutes = 5,
                    skillName = "One-Step Linear Equations",
                    featuredQuestionId = "Q0624",
                    roadOffsetFraction = 0.0f,
                    conceptTitle = "Equality as a Balanced Scale",
                    conceptOverview = "Every linear equation behaves like a balanced scale: whatever arithmetic operation you apply to the left expression must be applied identically to the right expression.",
                    formulaTitle = "Inverse Operation Principle",
                    formulaText = "x + a = b  =>  x = b - a\nk·x = b (k != 0)  =>  x = b / k",
                    workedExamplePrompt = "Solve 3x + 7 = 22 for x.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Undo addition first", "Subtract 7 from both sides: 3x = 22 - 7 = 15."),
                        LearnWorkedExampleStep(2, "Undo multiplication", "Divide both sides by 3: x = 15 / 3 = 5."),
                        LearnWorkedExampleStep(3, "Verify solution", "Substitute x = 5: 3(5) + 7 = 15 + 7 = 22.")
                    ),
                    keyTakeaways = listOf(
                        "Reverse order of operations (undo + / - before * / /).",
                        "Always plug your final value back into the original equation."
                    )
                ),
                LearnModuleNode(
                    id = "alg_m2",
                    chapterId = "alg_ch1",
                    number = 2,
                    title = "Multi-Step Equations & Distribution",
                    shortTitle = "Distribution",
                    description = "Expand parentheses cleanly, combine like terms, and avoid sign-flip traps across multi-term expressions.",
                    kind = LearnModuleKind.PRACTICE,
                    status = LearnModuleStatus.MASTERED,
                    masteryScore = 0.87f,
                    stars = 3,
                    xpReward = 35,
                    estimatedMinutes = 7,
                    skillName = "Multi-Step Linear Equations",
                    featuredQuestionId = "Q0624",
                    roadOffsetFraction = -0.52f,
                    conceptTitle = "Distribute, Combine, Isolate",
                    conceptOverview = "Before moving terms across the equals sign, simplify each side independently by distributing coefficients and grouping like terms.",
                    formulaTitle = "Distributive Identity",
                    formulaText = "a(bx + c) = abx + ac",
                    workedExamplePrompt = "Solve 2(x - 4) + 5 = 3x - 7.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Distribute 2", "2x - 8 + 5 = 3x - 7  =>  2x - 3 = 3x - 7."),
                        LearnWorkedExampleStep(2, "Collect x terms", "Subtract 2x from both sides: -3 = x - 7."),
                        LearnWorkedExampleStep(3, "Isolate x", "Add 7 to both sides: x = 4.")
                    ),
                    keyTakeaways = listOf(
                        "Watch negative signs outside parentheses: -(x - 3) = -x + 3.",
                        "Move variables to the side with the larger coefficient to stay positive."
                    )
                ),
                LearnModuleNode(
                    id = "alg_m3",
                    chapterId = "alg_ch1",
                    number = 3,
                    title = "Slope & Rate of Change",
                    shortTitle = "Slope",
                    description = "Connect algebraic slope formulas to visual rise-over-run geometry on the coordinate plane.",
                    kind = LearnModuleKind.THEOREM,
                    status = LearnModuleStatus.SOLVED,
                    masteryScore = 0.78f,
                    stars = 2,
                    xpReward = 40,
                    estimatedMinutes = 8,
                    skillName = "Slope & Intercept",
                    featuredQuestionId = "Q0624",
                    roadOffsetFraction = -0.78f,
                    conceptTitle = "Measuring Steepness Across Points",
                    conceptOverview = "Slope quantifies how fast y changes per unit increase in x. Positive slope rises left-to-right; negative slope falls; zero slope is horizontal.",
                    formulaTitle = "Two-Point Slope & Slope-Intercept",
                    formulaText = "m = (y2 - y1) / (x2 - x1)\ny = m·x + b",
                    workedExamplePrompt = "Find the equation of the line passing through (1, 3) and (4, 9).",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Compute slope m", "m = (9 - 3) / (4 - 1) = 6 / 3 = 2."),
                        LearnWorkedExampleStep(2, "Solve for y-intercept b", "3 = 2(1) + b  =>  b = 1."),
                        LearnWorkedExampleStep(3, "Write equation", "y = 2x + 1.")
                    ),
                    keyTakeaways = listOf(
                        "Parallel lines share identical slopes (m1 = m2).",
                        "Perpendicular lines satisfy m1 * m2 = -1."
                    )
                ),
                LearnModuleNode(
                    id = "alg_m4",
                    chapterId = "alg_ch1",
                    number = 4,
                    title = "Checkpoint Bonus: Speed Balance",
                    shortTitle = "Bonus Chest",
                    description = "Quick fluency sprint for extra XP and mastery confidence boost before Chapter 2.",
                    kind = LearnModuleKind.BONUS,
                    status = LearnModuleStatus.SOLVED,
                    masteryScore = 0.81f,
                    stars = 3,
                    xpReward = 75,
                    estimatedMinutes = 4,
                    skillName = "Algebraic Fluency",
                    featuredQuestionId = "Q0624",
                    roadOffsetFraction = -0.25f,
                    conceptTitle = "Mental Algebra Shortcuts",
                    conceptOverview = "Recognize common fractions, proportions, and zero-product shortcuts to solve equations in under 15 seconds.",
                    formulaTitle = "Cross-Multiplication Ratio",
                    formulaText = "a / b = c / d  <=>  a·d = b·c  (b, d != 0)",
                    workedExamplePrompt = "Solve (x + 2) / 5 = 3 / 2.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Cross-multiply", "2(x + 2) = 15  =>  2x + 4 = 15."),
                        LearnWorkedExampleStep(2, "Isolate x", "2x = 11  =>  x = 5.5.")
                    ),
                    keyTakeaways = listOf(
                        "Cross-multiplication only applies when a single fraction equals a single fraction."
                    )
                )
            )
        )

        val ch2 = LearnChapter(
            id = "alg_ch2",
            number = 2,
            title = "Systems & Linear Inequalities",
            subtitle = "Intersection points, substitution & shaded half-planes",
            accentColor = accent,
            modules = listOf(
                LearnModuleNode(
                    id = "alg_m5",
                    chapterId = "alg_ch2",
                    number = 5,
                    title = "Substitution & Elimination",
                    shortTitle = "Systems",
                    description = "Solve 2x2 linear systems by substituting isolated variables or eliminating matching coefficients.",
                    kind = LearnModuleKind.LESSON,
                    status = LearnModuleStatus.SOLVED,
                    masteryScore = 0.64f,
                    stars = 2,
                    xpReward = 45,
                    estimatedMinutes = 9,
                    skillName = "Systems of Equations",
                    featuredQuestionId = "Q0624",
                    roadOffsetFraction = 0.42f,
                    conceptTitle = "Where Two Lines Meet",
                    conceptOverview = "A solution (x, y) to a system satisfies both equations simultaneously. Parallel lines have 0 solutions; identical lines have infinitely many.",
                    formulaTitle = "Elimination Criterion",
                    formulaText = "a1·x + b1·y = c1\na2·x + b2·y = c2  (Unique iff a1·b2 != a2·b1)",
                    workedExamplePrompt = "Solve: 2x + y = 11 and x - y = 1.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Add equations to eliminate y", "(2x + x) + (y - y) = 11 + 1  =>  3x = 12."),
                        LearnWorkedExampleStep(2, "Find x", "x = 4."),
                        LearnWorkedExampleStep(3, "Back-substitute", "4 - y = 1  =>  y = 3. Solution: (4, 3).")
                    ),
                    keyTakeaways = listOf(
                        "Use substitution when one variable already has coefficient 1.",
                        "Use elimination when coefficients align or easily scale."
                    )
                ),
                LearnModuleNode(
                    id = "alg_m6",
                    chapterId = "alg_ch2",
                    number = 6,
                    title = "Inequality Direction & Intervals",
                    shortTitle = "Inequalities",
                    description = "Master interval notation, compound inequalities, and why multiplying by a negative reverses the sign.",
                    kind = LearnModuleKind.PRACTICE,
                    status = LearnModuleStatus.CURRENT,
                    masteryScore = 0.46f,
                    stars = 1,
                    xpReward = 50,
                    estimatedMinutes = 8,
                    skillName = "Linear Inequalities",
                    featuredQuestionId = "Q0624",
                    roadOffsetFraction = 0.78f,
                    conceptTitle = "Preserving Order on the Number Line",
                    conceptOverview = "Unlike equations, multiplying or dividing an inequality by a negative number mirrors values across zero, reversing the inequality direction.",
                    formulaTitle = "Negative Scaling Rule",
                    formulaText = "If c < 0 and a < b, then a·c > b·c\n|x - c| < r  <=>  c - r < x < c + r",
                    workedExamplePrompt = "Solve -3x + 5 <= 17.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Subtract 5", "-3x <= 12."),
                        LearnWorkedExampleStep(2, "Divide by -3 and flip sign", "x >= -4."),
                        LearnWorkedExampleStep(3, "Interval notation", "[-4, +infinity).")
                    ),
                    keyTakeaways = listOf(
                        "Always flip < / > when multiplying or dividing both sides by a negative.",
                        "Solid circle / bracket [ ] includes the endpoint; open ( ) excludes it."
                    ),
                    dktRecommendationReason = "DKT Mastery 46% (Developing) · High impact for Chapter 2 Boss"
                ),
                LearnModuleNode(
                    id = "alg_m7",
                    chapterId = "alg_ch2",
                    number = 7,
                    title = "Absolute Value Equations",
                    shortTitle = "Abs Value",
                    description = "Split distance expressions into two symmetric branches and check for extraneous roots.",
                    kind = LearnModuleKind.THEOREM,
                    status = LearnModuleStatus.AVAILABLE,
                    masteryScore = 0.38f,
                    stars = 0,
                    xpReward = 55,
                    estimatedMinutes = 9,
                    skillName = "Absolute Value",
                    featuredQuestionId = "Q0624",
                    roadOffsetFraction = 0.35f,
                    conceptTitle = "Distance From Zero",
                    conceptOverview = "|u| measures distance on the number line, so |u| = k (with k >= 0) splits into u = k and u = -k.",
                    formulaTitle = "Branching Rule",
                    formulaText = "|ax + b| = k  (k >= 0)  =>  ax + b = k  or  ax + b = -k",
                    workedExamplePrompt = "Solve |2x - 3| = 7.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Positive branch", "2x - 3 = 7  =>  2x = 10  =>  x = 5."),
                        LearnWorkedExampleStep(2, "Negative branch", "2x - 3 = -7  =>  2x = -4  =>  x = -2.")
                    ),
                    keyTakeaways = listOf(
                        "Isolate the absolute value bars before splitting into two cases.",
                        "If |expr| equals a negative number, there is no real solution."
                    )
                ),
                LearnModuleNode(
                    id = "alg_m8",
                    chapterId = "alg_ch2",
                    number = 8,
                    title = "Chapter 2 Boss: Systems Gauntlet",
                    shortTitle = "Boss Exam",
                    description = "Mixed timed challenge combining systems of equations, inequalities, and absolute value branches.",
                    kind = LearnModuleKind.BOSS,
                    status = LearnModuleStatus.LOCKED,
                    masteryScore = 0.22f,
                    stars = 0,
                    xpReward = 120,
                    estimatedMinutes = 12,
                    skillName = "Systems & Inequalities",
                    featuredQuestionId = "Q0624",
                    roadOffsetFraction = -0.30f,
                    conceptTitle = "Mixed Constraint Synthesis",
                    conceptOverview = "Combine linear systems with boundary constraints to solve real-world optimization word problems.",
                    formulaTitle = "Feasible Region",
                    formulaText = "x >= 0, y >= 0,  a·x + b·y <= c",
                    workedExamplePrompt = "Find intersection of y = 2x + 1 and x + y = 10.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Substitute y", "x + (2x + 1) = 10  =>  3x = 9  =>  x = 3."),
                        LearnWorkedExampleStep(2, "Compute y", "y = 2(3) + 1 = 7.")
                    ),
                    keyTakeaways = listOf(
                        "Check boundary points against every inequality in the system."
                    )
                )
            )
        )

        val ch3 = LearnChapter(
            id = "alg_ch3",
            number = 3,
            title = "Quadratics & Parabola Mastery",
            subtitle = "Factoring, completing the square & the discriminant",
            accentColor = Color(0xFF06B6D4),
            modules = listOf(
                LearnModuleNode(
                    id = "alg_m9",
                    chapterId = "alg_ch3",
                    number = 9,
                    title = "Factoring Trinomials",
                    shortTitle = "Factoring",
                    description = "Decompose ax^2 + bx + c into linear factors and apply the zero-product property.",
                    kind = LearnModuleKind.LESSON,
                    status = LearnModuleStatus.LOCKED,
                    masteryScore = 0.18f,
                    stars = 0,
                    xpReward = 60,
                    estimatedMinutes = 10,
                    skillName = "Factoring Quadratics",
                    featuredQuestionId = "Q1049",
                    roadOffsetFraction = -0.70f,
                    conceptTitle = "Zero-Product Property",
                    conceptOverview = "If a product A * B equals 0, at least one factor must be 0. Factoring turns degree-2 equations into two degree-1 equations.",
                    formulaTitle = "Sum-Product Pattern",
                    formulaText = "x^2 + (p + q)x + p·q = (x + p)(x + q)",
                    workedExamplePrompt = "Solve x^2 - 5x + 6 = 0.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Find p, q with p+q=-5 and p*q=6", "p = -2, q = -3."),
                        LearnWorkedExampleStep(2, "Factor & solve", "(x - 2)(x - 3) = 0  =>  x = 2 or x = 3.")
                    ),
                    keyTakeaways = listOf(
                        "Always factor out the greatest common factor (GCF) first."
                    )
                ),
                LearnModuleNode(
                    id = "alg_m10",
                    chapterId = "alg_ch3",
                    number = 10,
                    title = "Quadratic Formula & Discriminant",
                    shortTitle = "Quad Formula",
                    description = "Unlock universal quadratic roots and predict real vs complex solutions using b^2 - 4ac.",
                    kind = LearnModuleKind.THEOREM,
                    status = LearnModuleStatus.LOCKED,
                    masteryScore = 0.15f,
                    stars = 0,
                    xpReward = 70,
                    estimatedMinutes = 11,
                    skillName = "Quadratic Formula to Solve Quadratic Equation",
                    featuredQuestionId = "Q1049",
                    roadOffsetFraction = -0.15f,
                    conceptTitle = "Universal Quadratic Solver",
                    conceptOverview = "When factoring isn't clean over integers, completing the square gives the exact closed-form Quadratic Formula.",
                    formulaTitle = "Quadratic Formula & Discriminant",
                    formulaText = "x = (-b +/- sqrt(b^2 - 4ac)) / (2a)\nDelta = b^2 - 4ac",
                    workedExamplePrompt = "Analyze roots of 2x^2 - 4x + 2 = 0.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Compute discriminant", "Delta = (-4)^2 - 4(2)(2) = 16 - 16 = 0."),
                        LearnWorkedExampleStep(2, "Interpret & solve", "Delta = 0 means one repeated root: x = 4 / 4 = 1.")
                    ),
                    keyTakeaways = listOf(
                        "Delta > 0: 2 distinct real roots; Delta = 0: 1 repeated root; Delta < 0: complex roots."
                    )
                ),
                LearnModuleNode(
                    id = "alg_m11",
                    chapterId = "alg_ch3",
                    number = 11,
                    title = "Final Mastery: Algebra Capstone",
                    shortTitle = "Capstone",
                    description = "Comprehensive mastery exam covering linear systems, inequalities, and quadratic modeling.",
                    kind = LearnModuleKind.BOSS,
                    status = LearnModuleStatus.LOCKED,
                    masteryScore = 0.10f,
                    stars = 0,
                    xpReward = 150,
                    estimatedMinutes = 15,
                    skillName = "Algebra Capstone",
                    featuredQuestionId = "Q1049",
                    roadOffsetFraction = 0.45f,
                    conceptTitle = "End-to-End Algebraic Modeling",
                    conceptOverview = "Synthesize linear and quadratic tools to translate real-world problems into equations and verify domain constraints.",
                    formulaTitle = "Vertex Form",
                    formulaText = "y = a(x - h)^2 + k   with vertex (h, k)",
                    workedExamplePrompt = "Find vertex of y = x^2 - 6x + 11.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Complete the square", "y = (x - 3)^2 - 9 + 11 = (x - 3)^2 + 2."),
                        LearnWorkedExampleStep(2, "Read vertex", "Vertex is at (3, 2).")
                    ),
                    keyTakeaways = listOf(
                        "Vertex x-coordinate is always -b / (2a)."
                    )
                )
            )
        )

        return LearnCourseTrack(
            courseId = "course_alg_foundations",
            title = "Linear Equations & Inequalities",
            shortLabel = "Algebra I",
            categoryId = "algebra",
            levelLabel = "Level 1 · Core Track",
            description = "Follow the structured roadmap from inverse balance operations and slope intuition to systems, inequalities, and quadratic mastery.",
            guidebookFileName = "IntelIQ_Algebra_Guidebook_v2.pdf",
            accentColor = accent,
            meshColors = listOf(
                Color(0xFF8B5CF6),
                Color(0xFFA855F7),
                Color(0xFF6366F1),
                Color(0xFFE879F9)
            ),
            chapters = listOf(ch1, ch2, ch3),
            guidebookSections = listOf(
                LearnGuidebookSection(
                    chapterNumber = 1,
                    title = "Linear Equations & Slope",
                    summary = "Isolate variables using inverse operations in reverse PEMDAS order. Slope measures rise over run.",
                    keyFormula = "ax + b = c => x = (c - b)/a   |   m = (y2 - y1)/(x2 - x1)",
                    workedSample = "3(x - 2) = 12 => x - 2 = 4 => x = 6",
                    examTip = "Always distribute negative signs across every term inside parentheses."
                ),
                LearnGuidebookSection(
                    chapterNumber = 2,
                    title = "Systems & Inequalities",
                    summary = "Solve 2x2 systems via elimination or substitution. Reverse inequality signs when scaling by negatives.",
                    keyFormula = "If k < 0 and a <= b, then k·a >= k·b",
                    workedSample = "-2x + 4 > 10 => -2x > 6 => x < -3",
                    examTip = "Verify both equations in a system after solving for (x, y)."
                ),
                LearnGuidebookSection(
                    chapterNumber = 3,
                    title = "Quadratics & Parabolas",
                    summary = "Factor when integer pairs exist; otherwise use the Quadratic Formula and check the discriminant.",
                    keyFormula = "x = (-b +/- sqrt(b^2 - 4ac)) / (2a)",
                    workedSample = "x^2 - 5x + 6 = (x - 2)(x - 3) = 0 => x = 2, 3",
                    examTip = "Check Delta = b^2 - 4ac before computing square roots."
                )
            ),
            skillCharts = listOf(
                SkillChartPoint("One-Step Linear Equations", 0.92f, +4, 24),
                SkillChartPoint("Multi-Step Linear Equations", 0.87f, +7, 19),
                SkillChartPoint("Slope & Intercept", 0.78f, +5, 16),
                SkillChartPoint("Systems of Equations", 0.64f, +9, 14),
                SkillChartPoint("Linear Inequalities", 0.46f, +11, 11),
                SkillChartPoint("Absolute Value", 0.38f, +3, 8),
                SkillChartPoint("Quadratic Formula", 0.24f, +2, 5)
            ),
            masteryTrendHistory = listOf(0.32f, 0.38f, 0.44f, 0.49f, 0.57f, 0.63f, 0.68f)
        )
    }

    private fun buildProbabilityTrack(): LearnCourseTrack {
        val accent = Color(0xFF06B6D4)
        val ch1 = LearnChapter(
            id = "prob_ch1",
            number = 1,
            title = "Descriptive Stats & Visual Data",
            subtitle = "Quartiles, box-and-whisker plots & spread",
            accentColor = accent,
            modules = listOf(
                LearnModuleNode(
                    id = "prob_m1",
                    chapterId = "prob_ch1",
                    number = 1,
                    title = "Median, Quartiles & Box Plots",
                    shortTitle = "Box Plots",
                    description = "Read 5-number summaries and identify interquartile ranges at a glance.",
                    kind = LearnModuleKind.LESSON,
                    status = LearnModuleStatus.MASTERED,
                    masteryScore = 0.89f,
                    stars = 3,
                    xpReward = 30,
                    estimatedMinutes = 6,
                    skillName = "Box and Whisker",
                    featuredQuestionId = "Q0001",
                    roadOffsetFraction = 0.0f,
                    conceptTitle = "The Five-Number Summary",
                    conceptOverview = "A box-and-whisker plot splits sorted data into four equal 25% quarters using Min, Q1, Median (Q2), Q3, and Max.",
                    formulaTitle = "Interquartile Range",
                    formulaText = "IQR = Q3 - Q1\n50% of data lies inside [Q1, Q3]",
                    workedExamplePrompt = "Whiskers end at 12 and 40, box edges at 18 and 30, center line at 24. Find median and IQR.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Read median", "Center line inside the box = 24."),
                        LearnWorkedExampleStep(2, "Compute IQR", "Q3 - Q1 = 30 - 18 = 12.")
                    ),
                    keyTakeaways = listOf(
                        "Median divides the dataset in half (50% above, 50% below).",
                        "Box width = IQR, which resists extreme outliers."
                    )
                ),
                LearnModuleNode(
                    id = "prob_m2",
                    chapterId = "prob_ch1",
                    number = 2,
                    title = "Distributions & Expected Count",
                    shortTitle = "Distributions",
                    description = "Estimate population counts above or below percentile thresholds using quartiles.",
                    kind = LearnModuleKind.PRACTICE,
                    status = LearnModuleStatus.CURRENT,
                    masteryScore = 0.56f,
                    stars = 1,
                    xpReward = 40,
                    estimatedMinutes = 7,
                    skillName = "Box and Whisker",
                    featuredQuestionId = "Q0004",
                    roadOffsetFraction = -0.58f,
                    conceptTitle = "Percentiles in Action",
                    conceptOverview = "Each quartile boundary marks a 25% slice of the population. Knowing the total N lets you estimate exact counts per region.",
                    formulaTitle = "Percentile Count Estimate",
                    formulaText = "Count in [Q2, Max] approx 0.50 * N\nCount in [Q1, Max] approx 0.75 * N",
                    workedExamplePrompt = "200 students have median score 74. Roughly how many scored above 74?",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Apply median definition", "Half of 200 lies above the median."),
                        LearnWorkedExampleStep(2, "Calculate", "0.50 * 200 = 100 students.")
                    ),
                    keyTakeaways = listOf(
                        "25% of observations fall in each whisker and each half of the box."
                    ),
                    dktRecommendationReason = "DKT Mastery 56% (Intermediate) · Recommended next skill"
                ),
                LearnModuleNode(
                    id = "prob_m3",
                    chapterId = "prob_ch1",
                    number = 3,
                    title = "Sample Spaces & Events",
                    shortTitle = "Probability",
                    description = "Count favorable outcomes and apply complement rules for faster calculations.",
                    kind = LearnModuleKind.THEOREM,
                    status = LearnModuleStatus.AVAILABLE,
                    masteryScore = 0.42f,
                    stars = 0,
                    xpReward = 45,
                    estimatedMinutes = 8,
                    skillName = "Understanding Probabilities",
                    featuredQuestionId = "Q0004",
                    roadOffsetFraction = 0.48f,
                    conceptTitle = "Complement Rule Shortcut",
                    conceptOverview = "Sometimes counting what you DON'T want is far easier than counting every favorable outcome directly.",
                    formulaTitle = "Complement Identity",
                    formulaText = "P(A) = 1 - P(not A)\n0 <= P(A) <= 1",
                    workedExamplePrompt = "Two fair dice are rolled. Find P(sum >= 3).",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Find complement (sum < 3)", "Only (1, 1) gives sum 2, so P(sum = 2) = 1/36."),
                        LearnWorkedExampleStep(2, "Subtract from 1", "P(sum >= 3) = 1 - 1/36 = 35/36.")
                    ),
                    keyTakeaways = listOf(
                        "Whenever you see 'at least one', try 1 - P(none)."
                    )
                ),
                LearnModuleNode(
                    id = "prob_m4",
                    chapterId = "prob_ch1",
                    number = 4,
                    title = "Chapter 1 Boss: Probability Trial",
                    shortTitle = "Prob Boss",
                    description = "Put box plots, quartiles, and event probabilities together in a timed mastery quiz.",
                    kind = LearnModuleKind.BOSS,
                    status = LearnModuleStatus.LOCKED,
                    masteryScore = 0.25f,
                    stars = 0,
                    xpReward = 110,
                    estimatedMinutes = 10,
                    skillName = "Data & Probability",
                    featuredQuestionId = "Q0004",
                    roadOffsetFraction = 0.0f,
                    conceptTitle = "Unified Data & Chance",
                    conceptOverview = "Combine descriptive statistics with classical probability models.",
                    formulaTitle = "Expected Value",
                    formulaText = "E[X] = Sum(x_i * P(X = x_i))",
                    workedExamplePrompt = "Fair coin pays 4 if Heads, 0 if Tails. Find E[X].",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Multiply value by probability", "E[X] = 4*(0.5) + 0*(0.5) = 2.")
                    ),
                    keyTakeaways = listOf(
                        "Expected value is the long-run weighted average."
                    )
                )
            )
        )

        return LearnCourseTrack(
            courseId = "course_prob_stats",
            title = "Data Analysis & Probability",
            shortLabel = "Data & Prob.",
            categoryId = "data_prob",
            levelLabel = "Level 2 · Intermediate",
            description = "Master box-and-whisker summaries, quartiles, counting rules, and conditional probability through interactive intuition.",
            guidebookFileName = "IntelIQ_Probability_Guidebook.pdf",
            accentColor = accent,
            meshColors = listOf(
                Color(0xFF06B6D4),
                Color(0xFF38BDF8),
                Color(0xFF3B82F6),
                Color(0xFF2DD4BF)
            ),
            chapters = listOf(ch1),
            guidebookSections = listOf(
                LearnGuidebookSection(
                    chapterNumber = 1,
                    title = "Quartiles & Basic Probability",
                    summary = "Five-number summary splits data into quartiles; complement rule simplifies 'at least one' events.",
                    keyFormula = "IQR = Q3 - Q1   |   P(A) = 1 - P(A')",
                    workedSample = "P(at least 1 head in 3 flips) = 1 - (1/2)^3 = 7/8",
                    examTip = "Check whether events are with or without replacement."
                )
            ),
            skillCharts = listOf(
                SkillChartPoint("Box and Whisker", 0.72f, +8, 18),
                SkillChartPoint("Understanding Probabilities", 0.42f, +5, 9),
                SkillChartPoint("Permutations & Counting", 0.34f, +2, 6)
            ),
            masteryTrendHistory = listOf(0.28f, 0.36f, 0.41f, 0.48f, 0.55f, 0.60f, 0.64f)
        )
    }

    private fun buildGeometryTrack(): LearnCourseTrack {
        val accent = Color(0xFFF59E0B)
        val ch1 = LearnChapter(
            id = "geom_ch1",
            number = 1,
            title = "Triangles & Pythagorean Geometry",
            subtitle = "Right triangles, distance & area proofs",
            accentColor = accent,
            modules = listOf(
                LearnModuleNode(
                    id = "geom_m1",
                    chapterId = "geom_ch1",
                    number = 1,
                    title = "Angle Chasing & Triangles",
                    shortTitle = "Angles",
                    description = "Use parallel-line angle pairs and triangle sum invariants to unlock unknown angles.",
                    kind = LearnModuleKind.LESSON,
                    status = LearnModuleStatus.MASTERED,
                    masteryScore = 0.86f,
                    stars = 3,
                    xpReward = 30,
                    estimatedMinutes = 6,
                    skillName = "Triangle Angles",
                    featuredQuestionId = "Q0205",
                    roadOffsetFraction = 0.0f,
                    conceptTitle = "Triangle Angle Sum",
                    conceptOverview = "Interior angles of any Euclidean triangle sum to 180 degrees; exterior angles equal the sum of the two remote interior angles.",
                    formulaTitle = "Angle Invariants",
                    formulaText = "alpha + beta + gamma = 180 deg",
                    workedExamplePrompt = "In a triangle with angles 48 deg and 67 deg, find the third angle.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Sum known angles", "48 + 67 = 115 deg."),
                        LearnWorkedExampleStep(2, "Subtract from 180", "180 - 115 = 65 deg.")
                    ),
                    keyTakeaways = listOf(
                        "Isosceles triangles have equal base angles opposite equal sides."
                    )
                ),
                LearnModuleNode(
                    id = "geom_m2",
                    chapterId = "geom_ch1",
                    number = 2,
                    title = "Pythagorean Theorem & Triples",
                    shortTitle = "Pythagoras",
                    description = "Compute hypotenuses, missing legs, and coordinate distances using right-triangle geometry.",
                    kind = LearnModuleKind.THEOREM,
                    status = LearnModuleStatus.CURRENT,
                    masteryScore = 0.52f,
                    stars = 1,
                    xpReward = 45,
                    estimatedMinutes = 8,
                    skillName = "Pythagorean Theorem",
                    featuredQuestionId = "Q0205",
                    roadOffsetFraction = 0.55f,
                    conceptTitle = "Area of Squares on Triangle Sides",
                    conceptOverview = "In any right triangle, the square built on the hypotenuse equals the sum of the squares on the two legs.",
                    formulaTitle = "Pythagorean Identity",
                    formulaText = "a^2 + b^2 = c^2\nd = sqrt((x2 - x1)^2 + (y2 - y1)^2)",
                    workedExamplePrompt = "Legs are 6 cm and 8 cm. Find hypotenuse c.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Square both legs", "6^2 + 8^2 = 36 + 64 = 100."),
                        LearnWorkedExampleStep(2, "Take square root", "c = sqrt(100) = 10 cm.")
                    ),
                    keyTakeaways = listOf(
                        "Memorize common triples: (3,4,5), (5,12,13), (8,15,17) and their multiples."
                    ),
                    dktRecommendationReason = "DKT Mastery 52% · Core prerequisite for Coordinate Proofs"
                ),
                LearnModuleNode(
                    id = "geom_m3",
                    chapterId = "geom_ch1",
                    number = 3,
                    title = "Area & Volume Mastery Boss",
                    shortTitle = "Geom Boss",
                    description = "Composite figures, surface areas, and Pythagorean word challenges.",
                    kind = LearnModuleKind.BOSS,
                    status = LearnModuleStatus.LOCKED,
                    masteryScore = 0.28f,
                    stars = 0,
                    xpReward = 115,
                    estimatedMinutes = 11,
                    skillName = "Area & Volume",
                    featuredQuestionId = "Q0205",
                    roadOffsetFraction = -0.35f,
                    conceptTitle = "Decomposing Composite Shapes",
                    conceptOverview = "Break irregular polygons into right triangles and rectangles to calculate exact areas.",
                    formulaTitle = "Area Formulas",
                    formulaText = "A_triangle = (1/2)·b·h   |   A_circle = pi·r^2",
                    workedExamplePrompt = "Find area of a 6-8-10 right triangle.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Use perpendicular legs as base & height", "A = 0.5 * 6 * 8 = 24 sq units.")
                    ),
                    keyTakeaways = listOf(
                        "Base and height must always be perpendicular."
                    )
                )
            )
        )

        return LearnCourseTrack(
            courseId = "course_geom_core",
            title = "Euclidean & Coordinate Geometry",
            shortLabel = "Geometry",
            categoryId = "geometry",
            levelLabel = "Level 2 · Spatial Proofs",
            description = "Develop geometric proof intuition from angle relationships and the Pythagorean theorem to coordinate geometry.",
            guidebookFileName = "IntelIQ_Geometry_Guidebook.pdf",
            accentColor = accent,
            meshColors = listOf(
                Color(0xFFF59E0B),
                Color(0xFFFB923C),
                Color(0xFFF43F5E),
                Color(0xFFEC4899)
            ),
            chapters = listOf(ch1),
            guidebookSections = listOf(
                LearnGuidebookSection(
                    chapterNumber = 1,
                    title = "Triangles & Pythagoras",
                    summary = "Right triangle relationships drive distance formulas, trigonometry foundations, and area proofs.",
                    keyFormula = "a^2 + b^2 = c^2   |   A = (1/2)bh",
                    workedSample = "6^2 + 8^2 = 10^2 => c = 10",
                    examTip = "Check whether the unknown side is the hypotenuse c or a leg."
                )
            ),
            skillCharts = listOf(
                SkillChartPoint("Triangle Angles", 0.86f, +4, 15),
                SkillChartPoint("Pythagorean Theorem", 0.52f, +6, 12),
                SkillChartPoint("Area & Volume", 0.28f, +1, 4)
            ),
            masteryTrendHistory = listOf(0.30f, 0.35f, 0.42f, 0.48f, 0.54f, 0.58f)
        )
    }

    private fun buildCalculusTrack(): LearnCourseTrack {
        val accent = Color(0xFF10B981)
        val ch1 = LearnChapter(
            id = "calc_ch1",
            number = 1,
            title = "Limits, Continuity & Derivatives",
            subtitle = "Instantaneous rates of change & power rules",
            accentColor = accent,
            modules = listOf(
                LearnModuleNode(
                    id = "calc_m1",
                    chapterId = "calc_ch1",
                    number = 1,
                    title = "Intuition of Limits",
                    shortTitle = "Limits",
                    description = "Approach target points from left and right and resolve 0/0 indeterminate forms.",
                    kind = LearnModuleKind.LESSON,
                    status = LearnModuleStatus.CURRENT,
                    masteryScore = 0.35f,
                    stars = 0,
                    xpReward = 50,
                    estimatedMinutes = 9,
                    skillName = "Limits & Continuity",
                    featuredQuestionId = "Q1049",
                    roadOffsetFraction = 0.0f,
                    conceptTitle = "Behavior Near a Point",
                    conceptOverview = "A limit describes the value f(x) approaches as x gets arbitrarily close to c, even if f(c) itself has a removable hole.",
                    formulaTitle = "Factor & Cancel Strategy",
                    formulaText = "lim(x->c) (x^2 - c^2)/(x - c) = lim(x->c) (x + c) = 2c",
                    workedExamplePrompt = "Evaluate lim(x->3) (x^2 - 9)/(x - 3).",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Factor numerator", "(x - 3)(x + 3) / (x - 3)."),
                        LearnWorkedExampleStep(2, "Cancel & substitute x = 3", "x + 3 -> 3 + 3 = 6.")
                    ),
                    keyTakeaways = listOf(
                        "Direct substitution works whenever the function is continuous at c."
                    ),
                    dktRecommendationReason = "Recommended starting node · Builds foundation for Derivatives"
                ),
                LearnModuleNode(
                    id = "calc_m2",
                    chapterId = "calc_ch1",
                    number = 2,
                    title = "Power Rule & Tangent Slopes",
                    shortTitle = "Derivatives",
                    description = "Compute instantaneous rates of change and equations of tangent lines.",
                    kind = LearnModuleKind.THEOREM,
                    status = LearnModuleStatus.AVAILABLE,
                    masteryScore = 0.22f,
                    stars = 0,
                    xpReward = 60,
                    estimatedMinutes = 10,
                    skillName = "Derivatives",
                    featuredQuestionId = "Q1049",
                    roadOffsetFraction = -0.50f,
                    conceptTitle = "Slope at a Single Instant",
                    conceptOverview = "The derivative f'(x) is the limit of secant slopes as the step h shrinks to 0.",
                    formulaTitle = "Power Rule",
                    formulaText = "d/dx [x^n] = n · x^(n - 1)",
                    workedExamplePrompt = "Find the tangent slope of f(x) = x^3 - 4x at x = 2.",
                    workedExampleSteps = listOf(
                        LearnWorkedExampleStep(1, "Differentiate term by term", "f'(x) = 3x^2 - 4."),
                        LearnWorkedExampleStep(2, "Evaluate at x = 2", "f'(2) = 3(4) - 4 = 8.")
                    ),
                    keyTakeaways = listOf(
                        "The derivative of any constant is 0."
                    )
                )
            )
        )

        return LearnCourseTrack(
            courseId = "course_calc_intro",
            title = "Calculus I: Limits & Derivatives",
            shortLabel = "Calculus I",
            categoryId = "calculus",
            levelLabel = "Level 3 · Advanced",
            description = "Understand limits, continuity, differentiation rules, and tangent-line optimization.",
            guidebookFileName = "IntelIQ_Calculus_Guidebook.pdf",
            accentColor = accent,
            meshColors = listOf(
                Color(0xFF10B981),
                Color(0xFF34D399),
                Color(0xFF22D3EE),
                Color(0xFF14B8A6)
            ),
            chapters = listOf(ch1),
            guidebookSections = listOf(
                LearnGuidebookSection(
                    chapterNumber = 1,
                    title = "Limits & Power Rule",
                    summary = "Factor out zero denominators before evaluating limits; apply Power Rule for polynomial slopes.",
                    keyFormula = "d/dx [x^n] = n·x^(n-1)",
                    workedSample = "d/dx [5x^3] = 15x^2",
                    examTip = "Check left-hand and right-hand limits for piecewise functions."
                )
            ),
            skillCharts = listOf(
                SkillChartPoint("Limits & Continuity", 0.35f, +4, 5),
                SkillChartPoint("Derivatives", 0.22f, +2, 3)
            ),
            masteryTrendHistory = listOf(0.18f, 0.22f, 0.26f, 0.31f, 0.35f)
        )
    }
}

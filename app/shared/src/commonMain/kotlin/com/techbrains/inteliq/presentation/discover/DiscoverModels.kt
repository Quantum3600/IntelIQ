package com.techbrains.inteliq.presentation.discover

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class CourseLevel(val label: String, val levelNumber: Int) {
    BEGINNER("Beginner", 1),
    INTERMEDIATE("Intermediate", 2),
    ADVANCED("Advanced", 3)
}

enum class SheetSourceType(val label: String) {
    CURATED("Curated"),
    COMMUNITY("Community")
}

enum class SheetSourceFilter(val label: String) {
    ALL("All"),
    CURATED("Curated"),
    COMMUNITY("Community")
}

enum class CatalogSortOption(val label: String) {
    RECOMMENDED("Recommended"),
    POPULAR("Most Popular"),
    BEGINNER_FIRST("Beginner First"),
    SHORTEST("Shortest First")
}

@Immutable
data class DiscoverCategoryChip(
    val id: String,
    val label: String
)

@Immutable
data class DiscoverCourse(
    val id: String,
    val title: String,
    val description: String,
    val categoryId: String,
    val categoryLabel: String,
    val level: CourseLevel,
    val modulesCount: Int,
    val completedModules: Int,
    val questsCount: Int,
    val estimatedHours: Int,
    val enrolledCountLabel: String,
    val enrolledCountNumeric: Int,
    val rating: Double,
    val reviewCount: Int,
    val badgeTag: String? = null,
    val isPopular: Boolean = false,
    val isEnrolled: Boolean = false,
    val accentColor: Color,
    val meshColors: List<Color>,
    val syllabusModules: List<String> = emptyList(),
    val featuredQuestionId: String = "Q0001"
) {
    val progress: Float
        get() = if (modulesCount > 0) (completedModules.toFloat() / modulesCount.toFloat()).coerceIn(0f, 1f) else 0f

    val progressPercent: Int
        get() = (progress * 100).toInt()
}

@Immutable
data class DiscoverSheet(
    val id: String,
    val title: String,
    val description: String,
    val categoryId: String,
    val categoryLabel: String,
    val sourceType: SheetSourceType,
    val authorName: String,
    val problemCount: Int,
    val solvedCount: Int,
    val savesLabel: String,
    val difficultySummary: String,
    val isPopular: Boolean = true,
    val isSavedByMe: Boolean = false,
    val isCreatedByMe: Boolean = false,
    val featuredQuestionId: String = "Q0004",
    val sampleSkills: List<String> = emptyList(),
    val meshColors: List<Color> = sheetMeshColorsForCategory(categoryId)
) {
    val progress: Float
        get() = if (problemCount > 0) (solvedCount.toFloat() / problemCount.toFloat()).coerceIn(0f, 1f) else 0f

    val progressPercent: Int
        get() = (progress * 100).toInt()
}

fun sheetMeshColorsForCategory(categoryId: String): List<Color> = when (categoryId) {
    "algebra" -> listOf(
        Color(0xFFEC4899),
        Color(0xFFF43F5E),
        Color(0xFFFB7185),
        Color(0xFFA855F7)
    )
    "data_prob" -> listOf(
        Color(0xFF06B6D4),
        Color(0xFF38BDF8),
        Color(0xFF6366F1),
        Color(0xFF2DD4BF)
    )
    "geometry" -> listOf(
        Color(0xFFF59E0B),
        Color(0xFFFB923C),
        Color(0xFFF43F5E),
        Color(0xFFEAB308)
    )
    "arithmetic" -> listOf(
        Color(0xFF3B82F6),
        Color(0xFF60A5FA),
        Color(0xFF38BDF8),
        Color(0xFF818CF8)
    )
    "calculus" -> listOf(
        Color(0xFF10B981),
        Color(0xFF34D399),
        Color(0xFF22D3EE),
        Color(0xFF059669)
    )
    "discrete" -> listOf(
        Color(0xFF14B8A6),
        Color(0xFF10B981),
        Color(0xFF06B6D4),
        Color(0xFF6366F1)
    )
    else -> listOf(
        Color(0xFF8B5CF6),
        Color(0xFFA855F7),
        Color(0xFFEC4899),
        Color(0xFF6366F1)
    )
}

object DiscoverSeedData {
    val categories: List<DiscoverCategoryChip> = listOf(
        DiscoverCategoryChip("all", "All"),
        DiscoverCategoryChip("algebra", "Algebra"),
        DiscoverCategoryChip("geometry", "Geometry"),
        DiscoverCategoryChip("data_prob", "Data & Prob."),
        DiscoverCategoryChip("arithmetic", "Arithmetic"),
        DiscoverCategoryChip("calculus", "Calculus"),
        DiscoverCategoryChip("discrete", "Discrete Math")
    )

    val courses: List<DiscoverCourse> = listOf(
        DiscoverCourse(
            id = "course_alg_foundations",
            title = "Linear Equations & Inequalities",
            description = "Master variables, multi-step equations, slope-intercept form, and systems of inequalities with adaptive practice.",
            categoryId = "algebra",
            categoryLabel = "Algebra",
            level = CourseLevel.BEGINNER,
            modulesCount = 12,
            completedModules = 8,
            questsCount = 96,
            estimatedHours = 10,
            enrolledCountLabel = "14.2k",
            enrolledCountNumeric = 14200,
            rating = 4.9,
            reviewCount = 2410,
            badgeTag = "Popular",
            isPopular = true,
            isEnrolled = true,
            accentColor = Color(0xFF8B5CF6),
            meshColors = listOf(
                Color(0xFF8B5CF6),
                Color(0xFFA855F7),
                Color(0xFFE879F9),
                Color(0xFF6366F1)
            ),
            syllabusModules = listOf(
                "One-Step & Multi-Step Equations",
                "Graphing Linear Relationships",
                "Systems of Equations",
                "Linear Inequalities & Applications"
            ),
            featuredQuestionId = "Q0624"
        ),
        DiscoverCourse(
            id = "course_prob_stats",
            title = "Data Analysis & Probability",
            description = "Explore box-and-whisker plots, distributions, conditional probability, and combinatorics through visual intuition.",
            categoryId = "data_prob",
            categoryLabel = "Data & Prob.",
            level = CourseLevel.INTERMEDIATE,
            modulesCount = 14,
            completedModules = 5,
            questsCount = 112,
            estimatedHours = 14,
            enrolledCountLabel = "11.8k",
            enrolledCountNumeric = 11800,
            rating = 4.8,
            reviewCount = 1830,
            badgeTag = "Trending",
            isPopular = true,
            isEnrolled = true,
            accentColor = Color(0xFF06B6D4),
            meshColors = listOf(
                Color(0xFF06B6D4),
                Color(0xFF38BDF8),
                Color(0xFF3B82F6),
                Color(0xFF2DD4BF)
            ),
            syllabusModules = listOf(
                "Reading Box Plots & Quartiles",
                "Measures of Central Tendency",
                "Sample Spaces & Counting",
                "Independent & Dependent Events"
            ),
            featuredQuestionId = "Q0001"
        ),
        DiscoverCourse(
            id = "course_geom_core",
            title = "Euclidean & Coordinate Geometry",
            description = "Build spatial proof intuition from triangle congruence and the Pythagorean theorem to circle theorems.",
            categoryId = "geometry",
            categoryLabel = "Geometry",
            level = CourseLevel.INTERMEDIATE,
            modulesCount = 16,
            completedModules = 4,
            questsCount = 128,
            estimatedHours = 18,
            enrolledCountLabel = "9.6k",
            enrolledCountNumeric = 9600,
            rating = 4.9,
            reviewCount = 1540,
            badgeTag = "Top Rated",
            isPopular = true,
            isEnrolled = true,
            accentColor = Color(0xFFF59E0B),
            meshColors = listOf(
                Color(0xFFF59E0B),
                Color(0xFFFB923C),
                Color(0xFFF43F5E),
                Color(0xFFEC4899)
            ),
            syllabusModules = listOf(
                "Angles, Polygons & Parallel Lines",
                "Pythagorean Theorem & Distance",
                "Area, Surface Area & Volume",
                "Coordinate Proofs & Circles"
            ),
            featuredQuestionId = "Q0205"
        ),
        DiscoverCourse(
            id = "course_quadratics",
            title = "Quadratics & Polynomial Mastery",
            description = "Factoring, completing the square, discriminant intuition, and modeling parabolic trajectories.",
            categoryId = "algebra",
            categoryLabel = "Algebra",
            level = CourseLevel.ADVANCED,
            modulesCount = 10,
            completedModules = 0,
            questsCount = 85,
            estimatedHours = 12,
            enrolledCountLabel = "7.4k",
            enrolledCountNumeric = 7400,
            rating = 4.7,
            reviewCount = 980,
            badgeTag = "Recommended",
            isPopular = true,
            isEnrolled = false,
            accentColor = Color(0xFF6366F1),
            meshColors = listOf(
                Color(0xFF6366F1),
                Color(0xFF8B5CF6),
                Color(0xFF3B82F6),
                Color(0xFFA855F7)
            ),
            syllabusModules = listOf(
                "Factoring Quadratics",
                "Quadratic Formula & Discriminant",
                "Vertex Form & Parabolas",
                "Polynomial Roots"
            ),
            featuredQuestionId = "Q1049"
        ),
        DiscoverCourse(
            id = "course_number_sense",
            title = "Number Theory & Arithmetic Fluency",
            description = "Ratios, percentages, prime factorization, modular arithmetic, and mental estimation strategies.",
            categoryId = "arithmetic",
            categoryLabel = "Arithmetic",
            level = CourseLevel.BEGINNER,
            modulesCount = 8,
            completedModules = 0,
            questsCount = 70,
            estimatedHours = 6,
            enrolledCountLabel = "13.1k",
            enrolledCountNumeric = 13100,
            rating = 4.8,
            reviewCount = 2120,
            badgeTag = null,
            isPopular = false,
            isEnrolled = false,
            accentColor = Color(0xFF3B82F6),
            meshColors = listOf(
                Color(0xFF3B82F6),
                Color(0xFF60A5FA),
                Color(0xFF38BDF8),
                Color(0xFF6366F1)
            ),
            syllabusModules = listOf(
                "Fractions, Decimals & Percents",
                "Divisibility & Primes",
                "Proportions & Rates",
                "Modular Patterns"
            ),
            featuredQuestionId = "Q0004"
        ),
        DiscoverCourse(
            id = "course_calc_intro",
            title = "Calculus I: Limits & Derivatives",
            description = "Understand instantaneous change, continuity, differentiation rules, and real-world optimization.",
            categoryId = "calculus",
            categoryLabel = "Calculus",
            level = CourseLevel.ADVANCED,
            modulesCount = 15,
            completedModules = 0,
            questsCount = 120,
            estimatedHours = 20,
            enrolledCountLabel = "8.9k",
            enrolledCountNumeric = 8900,
            rating = 4.9,
            reviewCount = 1320,
            badgeTag = "New",
            isPopular = false,
            isEnrolled = false,
            accentColor = Color(0xFF10B981),
            meshColors = listOf(
                Color(0xFF10B981),
                Color(0xFF34D399),
                Color(0xFF22D3EE),
                Color(0xFF14B8A6)
            ),
            syllabusModules = listOf(
                "Limits & Continuity",
                "Definition of the Derivative",
                "Chain, Product & Quotient Rules",
                "Optimization & Curve Sketching"
            ),
            featuredQuestionId = "Q1049"
        ),
        DiscoverCourse(
            id = "course_discrete_logic",
            title = "Discrete Math & Logical Reasoning",
            description = "Sets, propositional logic, induction, graph theory fundamentals, and recurrence relations.",
            categoryId = "discrete",
            categoryLabel = "Discrete Math",
            level = CourseLevel.INTERMEDIATE,
            modulesCount = 11,
            completedModules = 0,
            questsCount = 88,
            estimatedHours = 13,
            enrolledCountLabel = "6.2k",
            enrolledCountNumeric = 6200,
            rating = 4.8,
            reviewCount = 740,
            badgeTag = null,
            isPopular = false,
            isEnrolled = false,
            accentColor = Color(0xFF14B8A6),
            meshColors = listOf(
                Color(0xFF14B8A6),
                Color(0xFF10B981),
                Color(0xFF06B6D4),
                Color(0xFF3B82F6)
            ),
            syllabusModules = listOf(
                "Propositional & Predicate Logic",
                "Sets, Relations & Functions",
                "Mathematical Induction",
                "Graphs & Trees"
            ),
            featuredQuestionId = "Q0001"
        )
    )

    val sheets: List<DiscoverSheet> = listOf(
        DiscoverSheet(
            id = "sheet_a2z_math",
            title = "A2Z Core Math Mastery Sheet",
            description = "Structured progression across arithmetic, algebra, geometry, and probability curated by IntelIQ.",
            categoryId = "algebra",
            categoryLabel = "Algebra",
            sourceType = SheetSourceType.CURATED,
            authorName = "IntelIQ Editorial",
            problemCount = 120,
            solvedCount = 46,
            savesLabel = "4.8k",
            difficultySummary = "Easy · Medium · Hard",
            isPopular = true,
            isSavedByMe = true,
            isCreatedByMe = false,
            featuredQuestionId = "Q0624",
            sampleSkills = listOf("Linear Equations", "Quadratic Formula", "Slope & Intercept")
        ),
        DiscoverSheet(
            id = "sheet_prob_sprint",
            title = "Data & Probability 50",
            description = "Fifty handpicked questions covering box plots, quartiles, permutations, and expected value.",
            categoryId = "data_prob",
            categoryLabel = "Data & Prob.",
            sourceType = SheetSourceType.CURATED,
            authorName = "IntelIQ Editorial",
            problemCount = 50,
            solvedCount = 22,
            savesLabel = "3.1k",
            difficultySummary = "Easy · Medium",
            isPopular = true,
            isSavedByMe = true,
            isCreatedByMe = false,
            featuredQuestionId = "Q0004",
            sampleSkills = listOf("Box and Whisker", "Understanding Probabilities", "Permutations")
        ),
        DiscoverSheet(
            id = "sheet_olympiad_warmups",
            title = "Olympiad Geometry Warmups",
            description = "Community-crafted problem set focusing on angle chasing, Pythagoras, and area decomposition.",
            categoryId = "geometry",
            categoryLabel = "Geometry",
            sourceType = SheetSourceType.COMMUNITY,
            authorName = "Aarav Mehta · MathClub",
            problemCount = 45,
            solvedCount = 9,
            savesLabel = "2.4k",
            difficultySummary = "Medium · Hard",
            isPopular = true,
            isSavedByMe = false,
            isCreatedByMe = false,
            featuredQuestionId = "Q0205",
            sampleSkills = listOf("Pythagorean Theorem", "Circle Angles", "Similar Triangles")
        ),
        DiscoverSheet(
            id = "sheet_mental_arithmetic",
            title = "Speed Arithmetic & Ratio Drills",
            description = "Community favorite for rapid fraction conversions, percentage deltas, and mental ratio checks.",
            categoryId = "arithmetic",
            categoryLabel = "Arithmetic",
            sourceType = SheetSourceType.COMMUNITY,
            authorName = "Priya Nair · QuantPrep",
            problemCount = 60,
            solvedCount = 0,
            savesLabel = "1.9k",
            difficultySummary = "Easy · Medium",
            isPopular = true,
            isSavedByMe = false,
            isCreatedByMe = false,
            featuredQuestionId = "Q0001",
            sampleSkills = listOf("Percent Change", "Ratios", "Fraction Arithmetic")
        ),
        DiscoverSheet(
            id = "sheet_discrete_graphs",
            title = "Discrete Logic & Combinatorics Pack",
            description = "Pigeonhole principle, Venn counting, and induction problems contributed by top learners.",
            categoryId = "discrete",
            categoryLabel = "Discrete Math",
            sourceType = SheetSourceType.COMMUNITY,
            authorName = "Rohan Verma · CS24",
            problemCount = 35,
            solvedCount = 0,
            savesLabel = "1.2k",
            difficultySummary = "Medium · Hard",
            isPopular = true,
            isSavedByMe = false,
            isCreatedByMe = false,
            featuredQuestionId = "Q0004",
            sampleSkills = listOf("Counting Principles", "Truth Tables", "Set Operations")
        ),
        DiscoverSheet(
            id = "sheet_my_weak_skills",
            title = "Weekend Quadratic & Geometry Review",
            description = "Personal revision sheet targeting quadratic roots and right-triangle word problems.",
            categoryId = "algebra",
            categoryLabel = "Algebra",
            sourceType = SheetSourceType.COMMUNITY,
            authorName = "You",
            problemCount = 24,
            solvedCount = 11,
            savesLabel = "Private",
            difficultySummary = "Medium · Hard",
            isPopular = false,
            isSavedByMe = true,
            isCreatedByMe = true,
            featuredQuestionId = "Q1049",
            sampleSkills = listOf("Quadratic Formula", "Pythagorean Theorem")
        )
    )
}

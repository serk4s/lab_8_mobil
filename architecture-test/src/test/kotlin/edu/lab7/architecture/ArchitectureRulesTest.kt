package edu.lab7.architecture

import com.lemonappdev.konsist.api.Konsist
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ArchitectureRulesTest {
    private val scope = Konsist.scopeFromProject(ignoreBuildConfig = true)
    private val productionFiles = scope.files.filterNot { file ->
        file.projectPath.contains("/src/test/") ||
            file.projectPath.contains("/src/androidTest/")
    }

    @Test
    fun domain_modules_do_not_depend_on_android_framework() {
        val domainFiles = productionFiles.filter { file -> file.projectPath.contains("/domain/") }

        assertTrue(domainFiles.isNotEmpty(), "Domain files are not found")

        domainFiles.forEach { file ->
            val androidImport = file.imports.firstOrNull { importDeclaration ->
                importDeclaration.name.startsWith("android.") ||
                    importDeclaration.name.startsWith("androidx.")
            }
            assertNull(
                actual = androidImport,
                message = "Domain file ${file.projectPath} depends on Android import ${androidImport?.name}",
            )
        }
    }

    @Test
    fun data_modules_do_not_depend_on_ui_components() {
        val dataFiles = productionFiles.filter { file -> file.projectPath.contains("/data/") }

        assertTrue(dataFiles.isNotEmpty(), "Data files are not found")

        dataFiles.forEach { file ->
            val uiImport = file.imports.firstOrNull { importDeclaration ->
                importDeclaration.name.contains(".ui.")
            }
            assertNull(
                actual = uiImport,
                message = "Data file ${file.projectPath} depends on UI import ${uiImport?.name}",
            )
        }
    }

    @Test
    fun feature_modules_do_not_depend_on_each_other_directly() {
        val featureFiles = productionFiles.filter { file -> file.projectPath.contains("/feature/") }
        val violations = mutableListOf<String>()

        featureFiles.forEach { file ->
            val featureName = file.projectPath.substringAfter("/feature/").substringBefore("/")

            file.imports.forEach { importDeclaration ->
                val importedFeature = importDeclaration.name
                    .takeIf { name -> name.startsWith("edu.lab7.feature.") }
                    ?.removePrefix("edu.lab7.feature.")
                    ?.substringBefore(".")
                if (importedFeature != null && importedFeature != featureName) {
                    violations += "${file.projectPath} imports ${importDeclaration.name}"
                }
            }
        }

        assertTrue(
            actual = violations.isEmpty(),
            message = "Cross-feature imports found:\n${violations.joinToString("\n")}",
        )
    }

    @Test
    fun use_cases_must_be_located_in_domain_layer() {
        val useCaseClasses = scope.classes()
            .filter { declaration -> declaration.name.endsWith("UseCase") }
            .filter { declaration -> !declaration.projectPath.contains("/src/test/") }

        assertTrue(useCaseClasses.isNotEmpty(), "No use case classes were found")

        val violations = useCaseClasses
            .filterNot { declaration -> declaration.projectPath.contains("/domain/") }
            .map { declaration -> declaration.projectPath }

        assertTrue(
            actual = violations.isEmpty(),
            message = "Use case classes outside domain layer:\n${violations.joinToString("\n")}",
        )
    }

    @Test
    fun repositories_are_interfaces_in_domain_and_implementations_in_data() {
        val repositoryInterfaces = scope.interfaces().filter { declaration ->
            declaration.name.endsWith("Repository") &&
                !declaration.projectPath.contains("/src/test/")
        }

        assertTrue(repositoryInterfaces.isNotEmpty(), "No repository interfaces were found")

        val interfaceViolations = repositoryInterfaces
            .filterNot { declaration -> declaration.projectPath.contains("/domain/") }
            .map { declaration -> declaration.projectPath }

        assertTrue(
            actual = interfaceViolations.isEmpty(),
            message = "Repository interfaces outside domain layer:\n${interfaceViolations.joinToString("\n")}",
        )

        val repositoryImplementations = scope.classes().filter { declaration ->
            declaration.parents().any { parent -> parent.name.endsWith("Repository") } &&
                !declaration.projectPath.contains("/src/test/")
        }

        assertTrue(repositoryImplementations.isNotEmpty(), "No repository implementations were found")

        val implementationViolations = repositoryImplementations
            .filterNot { declaration -> declaration.projectPath.contains("/data/") }
            .map { declaration -> declaration.projectPath }

        assertTrue(
            actual = implementationViolations.isEmpty(),
            message = "Repository implementations outside data layer:\n${implementationViolations.joinToString("\n")}",
        )
    }
}

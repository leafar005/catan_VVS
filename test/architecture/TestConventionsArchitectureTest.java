package architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

@AnalyzeClasses(packages = {"architecture", "board", "game", "integration", "performance", "runner", "support"},
        importOptions = ImportOption.OnlyIncludeTests.class)
class TestConventionsArchitectureTest {

    @ArchTest
    static final ArchRule topLevelTestsEndInTest =
            classes().that().areTopLevelClasses().and().resideOutsideOfPackage("support..")
                    .should().haveSimpleNameEndingWith("Test");
}

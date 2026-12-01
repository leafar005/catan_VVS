package architecture;

import board.Location;
import board.Structure;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchIgnore;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@AnalyzeClasses(packages = {"game", "board", "gui", "lib", "runner", "performance", "integration", "architecture"},
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule gameShouldNotDependOnGui =
            noClasses().that().resideInAPackage("game..")
                    .should().dependOnClassesThat().resideInAPackage("gui..");

    @ArchTest
    static final ArchRule gameShouldNotDependOnSwing =
            noClasses().that().resideInAPackage("game..")
                    .should().dependOnClassesThat().resideInAPackage("javax.swing..");

    @ArchTest
    static final ArchRule boardShouldNotDependOnRunnerOrPresentation =
            noClasses().that().resideInAPackage("board..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("runner..", "gui..", "javax.swing..", "java.awt..");

    @ArchTest
    static final ArchRule layoutShouldNotDependOnApplication =
            noClasses().that().resideInAPackage("lib..")
                    .should().dependOnClassesThat().resideInAnyPackage("board..", "game..", "gui..", "runner..");

    @ArchTest
    static final ArchRule presentationMayBeAccessedByLauncher =
            layeredArchitecture().consideringOnlyDependenciesInLayers()
                    .layer("Tablero").definedBy("board..")
                    .layer("Juego").definedBy("game..")
                    .layer("Presentación").definedBy("gui..")
                    .layer("Arranque").definedBy("runner..")
                    .whereLayer("Presentación").mayOnlyBeAccessedByLayers("Arranque");

    @ArchTest
    static final ArchRule domainAndRunnerFieldsArePrivate =
            fields().that().areDeclaredInClassesThat().resideInAnyPackage("board..", "game..", "runner..")
                    .should().bePrivate();

    @ArchTest
    static final ArchRule structuresStayInBoard =
            classes().that().areAssignableTo(Structure.class).should().resideInAPackage("board..");

    @ArchTest
    static final ArchRule locationsStayInBoard =
            classes().that().areAssignableTo(Location.class).should().resideInAPackage("board..");

    @ArchTest
    static final ArchRule structureDefinesAnAbstractBase =
            classes().that().haveFullyQualifiedName(Structure.class.getName())
                    .should().haveModifier(JavaModifier.ABSTRACT);

    @ArchIgnore(reason = "Issue pendiente (ciclos-paquetes): board ↔ game, game ↔ runner y gui ↔ runner")
    @ArchTest
    static final ArchRule productionPackagesShouldBeFreeOfCycles =
            slices().matching("(*)..").should().beFreeOfCycles();
}

package lt.vgtu.konspektai;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

import org.junit.jupiter.api.Test;

/**
 * Kiekvieno modulio vidinė sluoksnių architektūra:
 * <pre>
 * controller + dto  →  service + domain  →  repository + entity
 * </pre>
 * Valdikliai mato tik paslaugas, domeno modelius ir DTO; JPA esybės ir saugyklos lieka paslaugų sluoksnyje.
 * Kiti moduliai kviečia modulio paslaugas tiesiogiai (be atskirų API fasadų) ir mato tik jo {@code service} ir
 * {@code domain} paketus – tai Spring Modulith pavadintos sąsajos, jas tikrina {@code ModularityTest}.
 * Atvaizdavimai (esybė ↔ domenas, domenas → DTO) – MapStruct atvaizduotojai {@code entity} ir {@code dto} paketuose.
 */
class LayeredArchitectureTest {

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("lt.vgtu.konspektai");

    private static final DescribedPredicate<JavaClass> RECORD = DescribedPredicate.describe("records", JavaClass::isRecord);

    @Test
    void layersOnlyDependDownwards() {
        layeredArchitecture()
                .consideringOnlyDependenciesInLayers()
                .layer("Controller").definedBy("..controller..")
                .layer("Dto").definedBy("..dto..")
                .layer("Service").definedBy("..service..")
                .layer("Domain").definedBy("..domain..")
                .layer("Repository").definedBy("..repository..")
                .layer("Entity").definedBy("..entity..")
                .whereLayer("Controller").mayNotBeAccessedByAnyLayer()
                .whereLayer("Dto").mayOnlyBeAccessedByLayers("Controller")
                .whereLayer("Service").mayOnlyBeAccessedByLayers("Controller", "Service")
                .whereLayer("Domain").mayOnlyBeAccessedByLayers("Controller", "Dto", "Service", "Repository", "Entity")
                .whereLayer("Repository").mayOnlyBeAccessedByLayers("Service")
                .whereLayer("Entity").mayOnlyBeAccessedByLayers("Service", "Repository")
                .check(CLASSES);
    }

    @Test
    void domainIsFreeOfPersistenceAndWeb() {
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage("jakarta.persistence..", "org.springframework.web..",
                        "org.springframework.data..")
                .check(CLASSES);
    }

    @Test
    void everyModuleClassBelongsToALayer() {
        classes().that().resideInAPackage("lt.vgtu.konspektai..")
                .and().resideOutsideOfPackages("lt.vgtu.konspektai", "lt.vgtu.konspektai.shared..")
                .and().doNotHaveSimpleName("package-info")
                .should().resideInAnyPackage("..controller..", "..dto..", "..service..", "..domain..",
                        "..repository..", "..entity..")
                .because("modulio šaknyje nebelieka API fasadų – kiti moduliai naudoja paslaugas tiesiogiai")
                .check(CLASSES);
    }

    @Test
    void serviceResultsAreDomainModels() {
        noClasses().that().resideInAPackage("..service..").and().arePublic().should().beAssignableTo(Record.class)
                .because("paslaugų grąžinami modeliai priklauso domeno sluoksniui")
                .allowEmptyShould(true)
                .check(CLASSES);
    }

    @Test
    void entitiesAndRepositoriesLiveInTheirLayers() {
        classes().that().areAnnotatedWith(jakarta.persistence.Entity.class).should().resideInAPackage("..entity..")
                .check(CLASSES);
        classes().that().areAssignableTo(org.springframework.data.repository.Repository.class).and().areInterfaces()
                .should().resideInAPackage("..repository..")
                .check(CLASSES);
        classes().that().areAnnotatedWith(org.springframework.web.bind.annotation.RestController.class)
                .should().resideInAPackage("..controller..")
                .check(CLASSES);
    }
}

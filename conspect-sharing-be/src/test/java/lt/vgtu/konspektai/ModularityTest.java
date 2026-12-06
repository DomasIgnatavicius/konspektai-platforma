package lt.vgtu.konspektai;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * Modulinio monolito architektūros patikra: moduliai kreipiasi vienas į kitą tik per viešąsias
 * API klases (ne per {@code internal} ir {@code web} paketus), o priklausomybės neturi ciklų.
 */
class ModularityTest {

    private static final ApplicationModules MODULES = ApplicationModules.of(KonspektaiApplication.class);

    @Test
    void modulesRespectBoundaries() {
        MODULES.verify();
    }

    @Test
    void writesModuleDocumentation() {
        new Documenter(MODULES)
                .writeModulesAsPlantUml()
                .writeIndividualModulesAsPlantUml()
                .writeModuleCanvases();
    }
}

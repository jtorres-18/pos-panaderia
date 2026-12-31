package co.panaderia.pos.arquitectura;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Las dependencias solo apuntan hacia adentro (ADR 002). */
@AnalyzeClasses(packages = "co.panaderia.pos", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquitecturaTest {

    @ArchTest
    static final ArchRule elDominioNoDependeDeFrameworksNiDeOtrasCapas = noClasses()
            .that().resideInAPackage("..dominio..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "reactor..", "io.r2dbc..", "io.netty..",
                    "..aplicacion..", "..infraestructura..")
            .because("el dominio es Java puro con las reglas del negocio");

    @ArchTest
    static final ArchRule laAplicacionNoDependeDeLaInfraestructuraNiDeSpring = noClasses()
            .that().resideInAPackage("..aplicacion..")
            .should().dependOnClassesThat().resideInAnyPackage("..infraestructura..", "org.springframework..")
            .because("los casos de uso solo conocen puertos (interfaces); los adaptadores se conectan afuera");
}

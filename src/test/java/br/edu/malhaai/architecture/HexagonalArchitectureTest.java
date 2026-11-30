package br.edu.malhaai.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class HexagonalArchitectureTest {

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("br.edu.malhaai");
    }

    @Test
    void dominioNaoDeveDependerDeFrameworksNemDeOutrasCamadas() {
        noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "..application..",
                        "..infrastructure..",
                        "org.springframework..",
                        "jakarta.persistence..",
                        "jakarta.servlet..",
                        "tools.jackson..",
                        "com.fasterxml.jackson.."
                )
                .because("O domínio hexagonal deve permanecer 100% puro em Java, livre de frameworks e adapters")
                .check(classes);
    }

    @Test
    void aplicacaoNaoDeveDependerDeInfraestruturaNemDeFrameworks() {
        noClasses()
                .that().resideInAPackage("..application..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "..infrastructure..",
                        "org.springframework..",
                        "jakarta.persistence..",
                        "jakarta.servlet..",
                        "tools.jackson..",
                        "com.fasterxml.jackson.."
                )
                .because("A camada de aplicação deve depender apenas de domain e de suas próprias portas")
                .check(classes);
    }

    @Test
    void controllersDevemDependerApenasDePortasDeEntrada() {
        noClasses()
                .that().resideInAPackage("..infrastructure.adapter.in.web..")
                .and().haveSimpleNameEndingWith("Controller")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "..application.port.out..",
                        "..application.usecase..",
                        "..infrastructure.adapter.out.."
                )
                .because("Adapters de entrada REST devem acionar apenas inbound ports (application.port.in)")
                .check(classes);
    }
}

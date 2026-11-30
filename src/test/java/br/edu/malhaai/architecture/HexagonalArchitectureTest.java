package br.edu.malhaai.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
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

    @Test
    void adaptersDeSaidaNaoDevemDependerDeAdaptersDeEntrada() {
        noClasses()
                .that().resideInAPackage("..infrastructure.adapter.out..")
                .should().dependOnClassesThat()
                .resideInAPackage("..infrastructure.adapter.in..")
                .because("Adapters de saída nunca devem conhecer controllers ou filtros web")
                .check(classes);
    }

    @Test
    void entidadesJpaDevemResidirApenasNaCamadaDePersistencia() {
        classes()
                .that().areAnnotatedWith(Entity.class)
                .should().resideInAPackage("..infrastructure.adapter.out.persistence.entity..")
                .because("Entidades JPA são detalhes de infraestrutura isolados na persistência")
                .check(classes);
    }

    @Test
    void contratosDePortaDevemSerInterfaces() {
        classes()
                .that().resideInAnyPackage("..application.port.in..", "..application.port.out..")
                .and().haveSimpleNameEndingWith("UseCase")
                .or().haveSimpleNameEndingWith("Port")
                .should().beInterfaces()
                .because("Portas hexagonais de entrada e saída devem ser contratos (interfaces)")
                .check(classes);
    }
}

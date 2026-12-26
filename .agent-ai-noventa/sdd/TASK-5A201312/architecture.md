# Arquitetura do MVP

## Backend: arquitetura hexagonal

O domínio não depende de Spring MVC, JPA ou H2. Casos de uso orquestram regras e dependem de portas; adaptadores traduzem HTTP e persistência.

```text
backend/src/main/java/.../extinguisher/
  domain/Model.java                       # Modelos e regras sem frameworks
  application/MvpApplicationService.java # Casos de uso
  application/port/in/                    # Porta de entrada dos casos de uso
  application/port/out/                   # Portas de persistência
  application/dto/                        # Tipos da fronteira da aplicação
  adapter/in/rest/                        # Controllers, DTOs HTTP e erros
  adapter/out/persistence/                # Adaptadores JPA e mapper
  adapter/out/persistence/entity/         # Entidades JPA
  adapter/out/persistence/repository/     # Spring Data
  adapter/config/                         # Wiring de casos de uso
```

Dependências apontam para dentro: adaptadores dependem das portas/casos de uso; domínio não depende de adaptadores. O contrato externo está em `api-contract.md`.

## Frontend: React por temas de negócio

```text
frontend/
  src/
    shared/api/
    shared/ui/
    themes/
      dashboard/
      customers/
      extinguishers/
      service-orders/
      sales/
```

Cada tema concentra componentes e interações próprias; o shell cuida de navegação e módulos comuns de API/estilos não duplicam lógica. Vite gera `frontend/dist`, e Gradle empacota a saída como recursos estáticos do backend.

## Persistência

H2 em arquivo local no MVP. A porta de repositório abstrai essa escolha para permitir troca futura. Uma instalação representa uma empresa prestadora; autenticação e multi-tenant ficam fora do escopo.

# Cisco Switch Compliance Checker

Parser de configuração Cisco IOS e motor de regras de conformidade de rede, com um
cliente mock simulando uma API de gestão de dispositivos estilo Cisco DNA Center.

## Contexto

Projeto de estudo inspirado numa frente de trabalho real que desenvolvi profissionalmente:
integração com uma plataforma de gestão de rede Cisco para validar automaticamente se
switches de centros de distribuição estão configurados de acordo com políticas de
segurança (port-security, autenticação 802.1X/MAB, DHCP snooping). Este repositório é uma
implementação própria e original, construída do zero para fins de portfólio — não contém
nenhum código, dado ou configuração de nenhum empregador.

## O que o projeto faz

1. Simula um inventário de switches por site (`MockCiscoDnaClient`), no lugar de uma
   chamada real à API do Cisco DNA Center.
2. Faz o parsing do "show running-config" bruto de cada switch (`IosConfigParser`),
   extraindo por interface: modo (access/trunk), VLAN, port-security, 802.1X, MAC
   Authentication Bypass, spanning-tree portfast e DHCP snooping trust.
3. Roda um motor de regras de conformidade (`ComplianceRuleEngine`) contra a configuração
   parseada e gera um relatório de violações.

## Regras de conformidade implementadas

| Regra | O que valida |
|---|---|
| `PORT_SECURITY_REQUIRED` | Toda porta de acesso ativa deve ter port-security habilitado |
| `PORT_AUTHENTICATION_REQUIRED` | Toda porta de acesso ativa deve ter 802.1X ou MAC Authentication Bypass |
| `DHCP_SNOOPING_TRUST_BOUNDARY` | Porta de acesso nunca deve ser "trusted"; porta trunk (uplink) sempre deve ser |

## Stack

Java 21, Spring Boot 3.2.5, Lombok, JUnit 5 + AssertJ.

## Como rodar

```bash
./mvnw spring-boot:run
```

## Endpoints

```
GET  /api/devices?site=CD-Natal        -> lista switches (mock) de um site
GET  /api/devices/{deviceId}/compliance -> roda o parser + regras e retorna o relatório
```

Dispositivos disponíveis no mock: `sw-dc-natal-01` (config sem violações) e
`sw-dc-recife-03` (config com violações propositais, pra demonstrar o relatório).

Exemplo:

```bash
curl http://localhost:8080/api/devices/sw-dc-recife-03/compliance
```

## Rodando os testes

```bash
./mvnw test
```

## Próximos passos (backlog)

- Adicionar mais regras (ex: VLAN nativa em trunk não deve ser a VLAN 1 padrão)
- Persistir histórico de checagens (hoje é 100% stateless)
- Endpoint agregado de compliance por site (não só por dispositivo)

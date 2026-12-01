# Minha Rota Falada - protótipo Android 0.1.0

Projeto-fonte Android Studio para o Samsung Galaxy A35 (Android 8.0 ou superior).

## O que esta versão contém
- Tela inicial com Iniciar viagem e Encerrar viagem.
- Preferência de voz feminina/masculina (depende das vozes instaladas no Android; o aparelho pode não oferecer as duas opções).
- Modo de curiosidade rápida ou história mais completa.
- Serviço em primeiro plano para continuar recebendo atualizações de GPS com a tela bloqueada, depois de iniciado pelo usuário.
- Identificação aproximada do município por geocodificação reversa do Android.
- Pequena base local de textos para Barueri, Osasco, São Paulo e Carapicuíba.

## Limitações importantes desta versão
1. Ainda NÃO usa os polígonos oficiais de limites municipais do IBGE. A geocodificação reversa pode identificar o bairro, distrito ou município vizinho de forma imprecisa, e pode depender de serviço de rede no aparelho. Portanto, ainda não atende ao requisito de funcionamento totalmente offline em qualquer cidade do Brasil.
2. A base de histórias offline é demonstrativa e cobre somente quatro municípios. As histórias precisam de revisão e ampliação com fontes históricas confiáveis.
3. O mapa de apoio ainda não está integrado.
4. A seleção de gênero de voz é uma preferência. A disponibilidade real depende das vozes instaladas no mecanismo de Texto para Fala do Android.
5. O projeto foi preparado como código-fonte, mas não foi compilado nem testado em um aparelho físico nesta sessão. Não é um APK pronto.

## Como abrir e gerar APK
1. Instale o Android Studio em um computador.
2. Extraia este ZIP.
3. No Android Studio, escolha **Open** e selecione a pasta `MinhaRotaFalada`.
4. Aguarde a sincronização do Gradle. Use JDK 17.
5. Conecte o Galaxy A35 por USB, ative Opções do desenvolvedor e Depuração USB, e autorize o computador.
6. Execute pelo botão Run para instalar e testar. Para gerar APK: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Permissões
O Android solicitará localização e, conforme a versão, notificações. Para uso contínuo em segundo plano, verifique as permissões de localização e as configurações de bateria do sistema. O usuário deve iniciar a viagem com o app aberto.

## Próximas etapas para uma versão de viagem confiável
- Integrar limites municipais oficiais do IBGE em formato geográfico e detecção de entrada/saída por polígono.
- Empacotar os dados necessários para uso offline real.
- Ampliar e validar histórias e curiosidades de municípios brasileiros.
- Integrar mapa de apoio e testar coexistência de áudio com Waze/Google Maps.
- Testar permissões e comportamento em tela bloqueada no Galaxy A35.

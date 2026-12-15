# Publicação

- **Decidido em 2026-12-15: não publicar na Play por enquanto.** É difícil achar os testadores que a Play exige. As notas abaixo ficam guardadas para quando ele mudar de ideia.

- Preço: app gratuito, tudo liberado por 14 dias e depois desbloqueio único de R$ 4,99 (mesmo modelo do Ciclo Treino). Ainda não programado.
- Falta: política de privacidade em página pública (GitHub Pages), ícone e banner refeitos no Illustrator, formulário da permissão "Acesso a todos os arquivos" no Play Console.
- Texto da loja: dizer que arquivos mexidos no último minuto (gravações de tela recém-paradas, downloads em andamento) ficam para a próxima organização. Evita avaliação ruim de quem organiza logo depois de gravar.

## Permissão de instalar apps (2026-11-28)

- O app usa `REQUEST_INSTALL_PACKAGES` para abrir o instalador do sistema ao tocar num APK da lista. A Play pede uma **declaração** dessa permissão; justificar como "instalar o APK que a pessoa escolheu, pelo instalador do Android". Se for recusada, tirar o toque de instalar do APK.

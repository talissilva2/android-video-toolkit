# Como colocar o Android Video Toolkit no GitHub

1. Extraia o ZIP em uma pasta. O projeto fica dentro da pasta `android-video-toolkit`.
2. Abra o repositório público que você criou, `android-video-toolkit`.
3. Envie **o conteúdo** da pasta (não apenas o ZIP). No GitHub, use Add file > Upload files, ou use o Git no Codespaces. Preserve a estrutura de diretórios, inclusive `.github/workflows` e `.gitignore`.
4. Caso exista um README inicial vazio, substitua pelo README deste projeto. Confirme o commit.
5. Na aba Actions, veja o resultado do fluxo "Android CI". Ele tenta baixar as ferramentas, compilar o APK de demonstração e executar os testes unitários. O primeiro build pode demorar. Se falhar, consulte os logs e corrija antes de afirmar que o build funciona.
6. Para verificar vídeo real, rode os testes instrumentados em um aparelho/emulador com codec compatível.

## Se preferir usar o Codespaces

Carregue o ZIP no Codespaces (explorador de arquivos), abra o terminal na raiz do repositório e substitua o caminho acima pelo caminho real do arquivo:

```sh
# Na raiz do repositório!
unzip /caminho/Android-Video-Toolkit.zip -d /tmp/video-toolkit-import
cp -a /tmp/video-toolkit-import/android-video-toolkit/. .
git status
git add .
git commit -m "Add initial Android video toolkit source"
git push
```

Antes do commit, revise `git status` e não adicione chaves, tokens, dados de cliente ou arquivos privados. Se houver arquivos existentes, faça uma cópia antes de importar. Não é necessário divulgar o código do Shop Auto.

## Sobre programas para código aberto

O repositório é um projeto inicial e independente, sem histórico público, usuários, contribuidores ou impacto comprovados nesta entrega. Descreva-o honestamente quando solicitar qualquer benefício, e informe que a compilação/testes Android ainda estão pendentes até que sejam realizados. Criar um repositório público não garante elegibilidade, aprovação ou seis meses gratuitos de nenhuma assinatura.

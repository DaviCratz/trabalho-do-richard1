import com.sun.jna.Library;
import com.sun.jna.Native;
import java.util.Scanner;
import javax.swing.JFileChooser;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.io.FileInputStream;

public class Main {

    // Interface que representa a DLL, usando JNA
    public interface ImpressoraDLL extends Library {

        // Caminho completo para a DLL
        ImpressoraDLL INSTANCE = (ImpressoraDLL) Native.load(
                "C:\\Users\\davi_cratz\\Downloads\\Java-Aluno EM\\Java-Aluno EM\\XMLSAT.xml",
                ImpressoraDLL.class
        );

        int AbreConexaoImpressora(int tipo, String modelo, String conexao, int param);
        int FechaConexaoImpressora();
        int ImpressaoTexto(String dados, int posicao, int estilo, int tamanho);
        int Corte(int avanco);
        int ImpressaoQRCode(String dados, int tamanho, int nivelCorrecao);
        int ImpressaoCodigoBarras(int tipo, String dados, int altura, int largura, int HRI);
        int AvancaPapel(int linhas);
        int StatusImpressora(int param);
        int AbreGavetaElgin();
        int AbreGaveta(int pino, int ti, int tf);
        int SinalSonoro(int qtd, int tempoInicio, int tempoFim);
        int ModoPagina();
        int LimpaBufferModoPagina();
        int ImprimeModoPagina();
        int ModoPadrao();
        int PosicaoImpressaoHorizontal(int posicao);
        int PosicaoImpressaoVertical(int posicao);
        int ImprimeXMLSAT	(String dados, int param);
        int ImprimeXMLCancelamentoSAT(String dados, String assQRCode, int param);
    }

    private static boolean conexaoAberta = false;
    private static int tipo;
    private static String modelo;
    private static String conexao;
    private static int parametro;
    private static final Scanner scanner = new Scanner(System.in);

    private static String capturarEntrada(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine();
    }

    public static void configurarConexao() {
        if (!conexaoAberta) {
            tipo = Integer.parseInt(capturarEntrada("Digite o tipo de conexão (ex: 1 para USB, 2 para serial, etc.): "));
            modelo = capturarEntrada("Digite o modelo da impressora (ex: 'i9'): ");
            conexao = capturarEntrada("Digite a porta de conexão (ex: 'lp0' para Linux ou 'COM3' para Windows): ");
            parametro = Integer.parseInt(capturarEntrada("Digite o parâmetro adicional (ex: 0 para padrão): "));
            System.out.println("Parâmetros de conexão configurados com sucesso.");
        } else {
            System.out.println("Parâmetros de conexão já configurados. Pronto para abrir a conexão.");
        }
    }

    public static void abrirConexao() {
        if(!conexaoAberta){
            int retorno = ImpressoraDLL.INSTANCE.AbreConexaoImpressora(tipo,modelo,conexao,parametro);
            if (retorno == 0 ) {
                conexaoAberta = true;
                System.out.println("Conexao aberta com sucesso!");
            }
            else {
                System.out.println("Deu erro!Retorno..." +  retorno);
            }
        }

        else {
            System.out.println("a conexão já está aberta!");

        }
    }

    public static void fecharConexao() {

        if(conexaoAberta){

            int retorno = ImpressoraDLL.INSTANCE.FechaConexaoImpressora();

            if (retorno == 0){
                System.out.println("Conexão fechada com sucesso!" + retorno);

            }

            else {
                System.out.println("Erro ao fechar conexão" + retorno);

            }

        }
        else{
            System.out.println("Não tem nenhuma conexão aberta no momento");

        }

    }



    public static void imprimirTexto() {

        if (conexaoAberta) {

            int posicao = 0;
            int estilo   = 0;
            int tamanho  = 1;

            System.out.println("Digite o texto para impressão:");
            String texto = scanner.nextLine();

            int retorno = ImpressoraDLL.INSTANCE.ImpressaoTexto(texto, posicao, estilo, tamanho);

            if (retorno == 0) {
                System.out.println("Texto impresso com sucesso!");
            } else {
                System.out.println("Erro ao imprimir texto. Código: " + retorno);
            }

        } else {
            System.out.println("Erro: Conexão não está aberta.");
        }
    }




    public static void imprimirQRCode() {

        if (conexaoAberta) {

            int tamanhoQRCode = 4;
            int nivelCorrecao = 2; // Q
            int modelo = 1;

            System.out.println("Digite os dados do QR Code:");
            String dados = scanner.nextLine();

            int retorno = ImpressoraDLL.INSTANCE.ImpressaoQRCode(
                    dados,
                    tamanhoQRCode,
                    nivelCorrecao
            );

            if (retorno == 0) {
                System.out.println("QR Code impresso com sucesso!");
                ImpressoraDLL.INSTANCE.AvancaPapel(5);
            } else {
                System.out.println("Erro ao imprimir QR Code. Código: " + retorno);
            }

        } else {
            System.out.println("Erro: Conexão não está aberta.");
        }
    }



    public static void imprimirCodBarras() {

        if (!conexaoAberta) {
            System.out.println("Não há conexão em aberto");
            return;
        }

        int tipo = 8;
        String dados = "{A012345678912";
        int altura = 100;
        int largura = 2;
        int hri = 3;

        int retorno = ImpressoraDLL.INSTANCE.ImpressaoCodigoBarras(
                tipo,
                dados,
                altura,
                largura,
                hri
        );

        if (retorno != 0) {
            System.out.println("Erro ao imprimir código de barras. Código: " + retorno);
        } else {
            System.out.println("Código de barras impresso com sucesso!");
            ImpressoraDLL.INSTANCE.AvancaPapel(5);
        }
    }



    public static void abrirGavetaElgin() {

        if (conexaoAberta) {

            int retorno = ImpressoraDLL.INSTANCE.AbreGavetaElgin();

            if (retorno == 0) {
                System.out.println("Gaveta aberta com sucesso!");
            } else {
                System.out.println("Erro ao abrir gaveta Elgin. Código de retorno: " + retorno);
            }

        } else {
            System.out.println("Erro: Conexão não está aberta.");
        }
    }


    public static void abrirGaveta() {

        if (conexaoAberta) {

            System.out.println("Digite o pino da gaveta (normalmente 0 ou 1):");
            int pino = Integer.parseInt(scanner.nextLine());

            System.out.println("Digite o tempo de início do pulso (em ms) — ex: 100:");
            int ti = Integer.parseInt(scanner.nextLine());

            System.out.println("Digite o tempo de fim do pulso (em ms) — ex: 200:");
            int tf = Integer.parseInt(scanner.nextLine());

            int retorno = ImpressoraDLL.INSTANCE.AbreGaveta(pino, ti, tf);

            if (retorno == 0) {
                System.out.println("Gaveta aberta com sucesso!");
            } else {
                System.out.println("Erro ao abrir gaveta. Código de retorno: " + retorno);
            }

        } else {
            System.out.println("Erro: Conexão não está aberta.");
        }
    }


    public static void sinalSonoro() {

        if (conexaoAberta) {

            System.out.println("Digite a quantidade de beeps:");
            int qtd = Integer.parseInt(scanner.nextLine());

            System.out.println("Digite o tempo inicial do beep (em ms) — ex: 100:");
            int tempoInicio = Integer.parseInt(scanner.nextLine());

            System.out.println("Digite o tempo final do beep (em ms) — ex: 200:");
            int tempoFim = Integer.parseInt(scanner.nextLine());

            int retorno = ImpressoraDLL.INSTANCE.SinalSonoro(qtd, tempoInicio, tempoFim);

            if (retorno == 0) {
                System.out.println("Sinal sonoro executado com sucesso!");
            } else {
                System.out.println("Erro ao executar sinal sonoro. Código de retorno: " + retorno);
            }

        } else {
            System.out.println("Erro: Conexão não está aberta.");
        }
    }




    public static void impressaoXMLSAT() {
        if (!conexaoAberta) {
            System.out.println("Não há conexão em aberto");
        } else {
            String dados = "path=C:\\Users\\davi_cratz\\Downloads\\Java-Aluno EM\\Java-Aluno EM\\XMLSAT.xml";

            int retorno = ImpressoraDLL.INSTANCE.ImprimeXMLSAT(dados, 0);

            if (retorno != 0) {
                System.out.println("Erro ao imprimir XML SAT: " + retorno);
            }
        }
    }



    public static void main(String[] args) {
        while (true) {
            System.out.println("\n*************************************************");
            System.out.println("**************** MENU IMPRESSORA *******************");
            System.out.println("*************************************************\n");

            System.out.println("1  - Configurar Conexao");
            System.out.println("2  - Abrir Conexao");
            System.out.println("3  - Impressao Texto");
            System.out.println("4  - Impressao QRCode");
            System.out.println("5  - Impressao Cod Barras");
            System.out.println("6  - Impressao XML SAT");
            System.out.println("7  - Impressao XML Canc SAT");
            System.out.println("8  - Abrir Gaveta Elgin");
            System.out.println("9  - Abrir Gaveta");
            System.out.println("10 - Sinal Sonoro");
            System.out.println("0  - Fechar Conexao e Sair");
            System.out.println("--------------------------------------");

            String escolha = capturarEntrada("\nDigite a opção desejada: ");

            if (escolha.equals("0")) {
                fecharConexao();
                System.out.println("Programa encerrado.");
                break;
            }

            switch (escolha) {
                case "1":
                    configurarConexao();
                    break;
                case "2":
                    abrirConexao();
                    break;
                case "3":
                    imprimirTexto();
                    break;

                case "4":
                    imprimirQRCode() ;
                    break;

                case "5":
                    imprimirCodBarras();
                    break;

                case "6":
                    if (conexaoAberta) {
                        JFileChooser fileChooser = new JFileChooser();
                        fileChooser.setCurrentDirectory(new File(".")); // Diretório atual do programa
                        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Arquivos XML", "xml"));

                        int result = fileChooser.showOpenDialog(null);

                        if (result == JFileChooser.APPROVE_OPTION) {
                            File selectedFile = fileChooser.getSelectedFile();
                            String path = selectedFile.getAbsolutePath();

                            try {
                                String conteudoXML = lerArquivoComoString(path);
                                int retImpXMLSAT = ImpressoraDLL.INSTANCE.ImprimeXMLSAT(conteudoXML, 0);
                                ImpressoraDLL.INSTANCE.Corte(5);
                                System.out.println(retImpXMLSAT == 0 ? "Impressão de XML realizada" : "Erro ao realizar a impressão do XML SAT! Retorno: " + retImpXMLSAT);
                            } catch (IOException e) {
                                System.out.println("Erro ao ler o arquivo XML: " + e.getMessage());
                            }
                        } else {
                            System.out.println("Nenhum arquivo selecionado.");
                        }
                    } else {
                        System.out.println("Erro: Conexão não está aberta.");
                    }
                    break;

                case "7":
                    if (conexaoAberta) {
                        JFileChooser fileChooser = new JFileChooser();
                        fileChooser.setCurrentDirectory(new File(".")); // Diretório atual do programa
                        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Arquivos XML", "xml"));
                        String assQRCode = "Q5DLkpdRijIRGY6YSSNsTWK1TztHL1vD0V1Jc4spo/CEUqICEb9SFy82ym8EhBRZjbh3btsZhF+sjHqEMR159i4agru9x6KsepK/q0E2e5xlU5cv3m1woYfgHyOkWDNcSdMsS6bBh2Bpq6s89yJ9Q6qh/J8YHi306ce9Tqb/drKvN2XdE5noRSS32TAWuaQEVd7u+TrvXlOQsE3fHR1D5f1saUwQLPSdIv01NF6Ny7jZwjCwv1uNDgGZONJdlTJ6p0ccqnZvuE70aHOI09elpjEO6Cd+orI7XHHrFCwhFhAcbalc+ZfO5b/+vkyAHS6CYVFCDtYR9Hi5qgdk31v23w==";

                        int result = fileChooser.showOpenDialog(null);

                        if (result == JFileChooser.APPROVE_OPTION) {
                            File selectedFile = fileChooser.getSelectedFile();
                            String path = selectedFile.getAbsolutePath();

                            try {
                                String conteudoXML = lerArquivoComoString(path);
                                int retImpCanXMLSAT = ImpressoraDLL.INSTANCE.ImprimeXMLCancelamentoSAT(conteudoXML, assQRCode, 0);
                                ImpressoraDLL.INSTANCE.Corte(5);
                                System.out.println(retImpCanXMLSAT == 0 ? "Impressão de XML de Cancelamento realizada" : "Erro ao realizar a impressão do XML de Cancelamento SAT! Retorno: " + retImpCanXMLSAT);
                            } catch (IOException e) {
                                System.out.println("Erro ao ler o arquivo XML: " + e.getMessage());
                            }
                        } else {
                            System.out.println("Nenhum arquivo selecionado.");
                        }
                    } else {
                        System.out.println("Erro: Conexão não está aberta.");
                    }
                    break;


                case "8":
                    abrirGavetaElgin();
                    break;

                case "9":
                    abrirGaveta();
                    break;
                case "10":
                    sinalSonoro();

                    break;
                default:
                    System.out.println("OPÇÃO INVÁLIDA");
            }
        }

        scanner.close();
    }

    private static String lerArquivoComoString(String path) throws IOException {
        FileInputStream fis = new FileInputStream(path);
        byte[] data = fis.readAllBytes();
        fis.close();
        return new String(data, StandardCharsets.UTF_8);
    }

}

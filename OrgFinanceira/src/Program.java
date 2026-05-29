import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Program extends JFrame {
    private final double[] valores = new double[31];
    private final LocalDate[] datas = new LocalDate[31];
    private final boolean[] temValor = new boolean[31];
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public Program() {
        super("OrgFinanceira");
        Locale.setDefault(Locale.US);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(380, 220);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel title = new JLabel("Controle de ganhos mensais", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        add(createButton("Adicionar valor", e -> adicionarValor()), gbc);

        gbc.gridx = 1;
        add(createButton("Editar valor", e -> editarValor()), gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        add(createButton("Mostrar registros", e -> mostrarRegistros()), gbc);

        gbc.gridx = 1;
        add(createButton("Sair", e -> sair()), gbc);
    }

    private JButton createButton(String text, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.addActionListener(listener);
        return button;
    }

    private void adicionarValor() {
        Integer dia = lerDia("Informe o dia do mês (1-31):");
        if (dia == null) {
            return;
        }

        String valorTexto = JOptionPane.showInputDialog(this, "Valor ganho em reais:", "Adicionar valor", JOptionPane.PLAIN_MESSAGE);
        if (valorTexto == null || valorTexto.trim().isEmpty()) {
            return;
        }

        try {
            double valor = Double.parseDouble(valorTexto.replace(',', '.'));
            valores[dia - 1] = valor;
            datas[dia - 1] = LocalDate.now();
            temValor[dia - 1] = true;
            JOptionPane.showMessageDialog(this,
                    "Valor salvo para o dia " + dia + " em " + datas[dia - 1].format(formatter),
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valor inválido. Use um número como 1234.56.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarValor() {
        Integer dia = lerDia("Informe o dia do mês a editar (1-31):");
        if (dia == null) {
            return;
        }

        if (!temValor[dia - 1]) {
            JOptionPane.showMessageDialog(this, "Nenhum valor registrado para esse dia.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String atual = String.format("R$ %.2f", valores[dia - 1]);
        String novoValorTexto = JOptionPane.showInputDialog(this,
                "Valor atual para o dia " + dia + ": " + atual + "\nNovo valor em reais:",
                "Editar valor", JOptionPane.PLAIN_MESSAGE);
        if (novoValorTexto == null || novoValorTexto.trim().isEmpty()) {
            return;
        }

        try {
            double novoValor = Double.parseDouble(novoValorTexto.replace(',', '.'));
            valores[dia - 1] = novoValor;
            datas[dia - 1] = LocalDate.now();
            JOptionPane.showMessageDialog(this,
                    "Valor atualizado para o dia " + dia + " em " + datas[dia - 1].format(formatter),
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valor inválido. Use um número como 1234.56.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarRegistros() {
        StringBuilder relatorio = new StringBuilder();
        for (int i = 0; i < valores.length; i++) {
            if (temValor[i]) {
                relatorio.append("Dia ").append(i + 1)
                        .append(": R$ ").append(String.format("%.2f", valores[i]))
                        .append(" | Salvo em: ").append(datas[i].format(formatter))
                        .append("\n");
            }
        }

        if (relatorio.length() == 0) {
            JOptionPane.showMessageDialog(this, "Nenhum registro encontrado.", "Registros", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JTextArea textArea = new JTextArea(relatorio.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(340, 240));

        JOptionPane.showMessageDialog(this, scrollPane, "Registros de valores", JOptionPane.INFORMATION_MESSAGE);
    }

    private void sair() {
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja encerrar o programa e ver o relatório final de ganhos?",
                "Sair", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        StringBuilder relatorio = new StringBuilder("Relatório final de ganhos:\n");
        boolean temRegistros = false;
        for (int i = 0; i < valores.length; i++) {
            if (temValor[i]) {
                relatorio.append("Dia ").append(i + 1)
                        .append(": R$ ").append(String.format("%.2f", valores[i]))
                        .append(" | Salvo em: ").append(datas[i].format(formatter))
                        .append("\n");
                temRegistros = true;
            }
        }
        if (!temRegistros) {
            relatorio.append("Nenhum registro encontrado.\n");
        }

        JTextArea textArea = new JTextArea(relatorio.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(340, 260));

        JOptionPane.showMessageDialog(this, scrollPane, "Relatório final", JOptionPane.INFORMATION_MESSAGE);
        System.exit(0);
    }

    private Integer lerDia(String mensagem) {
        String diaTexto = JOptionPane.showInputDialog(this, mensagem, "Dia do mês", JOptionPane.PLAIN_MESSAGE);
        if (diaTexto == null || diaTexto.trim().isEmpty()) {
            return null;
        }

        try {
            int dia = Integer.parseInt(diaTexto.trim());
            if (dia < 1 || dia > 31) {
                JOptionPane.showMessageDialog(this, "Dia inválido. Informe um número de 1 a 31.", "Erro", JOptionPane.ERROR_MESSAGE);
                return null;
            }
            return dia;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Dia inválido. Informe um número inteiro.", "Erro", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Program gui = new Program();
            gui.setVisible(true);
        });
    }
}


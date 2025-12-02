import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class App {
    public static void main(String[] args) {
        Client client = new Client("João", "joao@email.com");

        DiscountPolicy discountPolicy = new PercentageDiscountPolicy(0.10);
        EmailService emailService = new EmailService();

        Order order = new Order(client, discountPolicy, emailService);

        order.addItem("Notebook", 1, 3500.0);
        order.addItem("Mouse", 2, 80.0);

        InvoicePrinter printer = new InvoicePrinter();
        printer.print(order);

        order.sendConfirmationEmail();
    }
}

/**
 * Representa o cliente da aplicação.
 */
class Client {
    private final String name;
    private final String email;

    public Client(String name, String email) {
        // Aqui poderíamos validar formato de email, etc.
        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}

/**
 * Representa um item de pedido: produto, quantidade e preço unitário.
 */
class OrderItem {
    private final String productName;
    private final int quantity;
    private final double unitPrice;

    public OrderItem(String productName, int quantity, double unitPrice) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Preço unitário não pode ser negativo.");
        }
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getTotal() {
        return quantity * unitPrice;
    }
}

/**
 * Política de desconto genérica.
 */
interface DiscountPolicy {
    double calculateDiscount(double amount);
}

/**
 * Política de desconto percentual (ex: 10%).
 */
class PercentageDiscountPolicy implements DiscountPolicy {

    private final double rate;

    public PercentageDiscountPolicy(double rate) {
        if (rate < 0 || rate > 1) {
            throw new IllegalArgumentException("Taxa de desconto deve estar entre 0 e 1.");
        }
        this.rate = rate;
    }

    @Override
    public double calculateDiscount(double amount) {
        return amount * rate;
    }

    public double getRate() {
        return rate;
    }
}

/**
 * Entidade de domínio Pedido.
 */
class Order {

    private final Client client;
    private final List<OrderItem> items = new ArrayList<>();
    private final DiscountPolicy discountPolicy;
    private final EmailService emailService;

    public Order(Client client, DiscountPolicy discountPolicy, EmailService emailService) {
        if (client == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo.");
        }
        if (discountPolicy == null) {
            throw new IllegalArgumentException("Política de desconto não pode ser nula.");
        }
        if (emailService == null) {
            throw new IllegalArgumentException("Serviço de e-mail não pode ser nulo.");
        }
        this.client = client;
        this.discountPolicy = discountPolicy;
        this.emailService = emailService;
    }

    public Client getClient() {
        return client;
    }

    public void addItem(String productName, int quantity, double unitPrice) {
        OrderItem item = new OrderItem(productName, quantity, unitPrice);
        items.add(item);
    }

    public List<OrderItem> getItems() {
        // Protege a coleção contra modificações externas
        return Collections.unmodifiableList(items);
    }

    public double calculateSubtotal() {
        double subtotal = 0.0;
        for (OrderItem item : items) {
            subtotal += item.getTotal();
        }
        return subtotal;
    }

    public double calculateDiscount() {
        return discountPolicy.calculateDiscount(calculateSubtotal());
    }

    public double calculateTotal() {
        return calculateSubtotal() - calculateDiscount();
    }

    /**
     * Método de alto nível que oculta o uso do serviço de e-mail.
     */
    public void sendConfirmationEmail() {
        String message = buildConfirmationMessage();
        emailService.sendEmail(client.getEmail(), message);
    }

    private String buildConfirmationMessage() {
        // Isola a construção da mensagem em um método auxiliar
        return "Pedido recebido! Obrigado pela compra, " + client.getName() + "!";
    }
}

/**
 * Serviço de envio de e-mails (infraestrutura).
 */
class EmailService {
    public void sendEmail(String to, String message) {
        System.out.println("Enviando e-mail para " + to + ": " + message);
    }
}

/**
 * Responsável por imprimir a fatura de um pedido.
 */
class InvoicePrinter {

    public void print(Order order) {
        printHeader(order.getClient());
        printItems(order.getItems());
        printTotals(order);
    }

    private void printHeader(Client client) {
        System.out.println("Cliente: " + client.getName());
    }

    private void printItems(List<OrderItem> items) {
        for (OrderItem item : items) {
            printItemLine(item);
        }
    }

    private void printItemLine(OrderItem item) {
        System.out.println(item.getQuantity() + "x "
                + item.getProductName()
                + " - R$" + item.getUnitPrice());
    }

    private void printTotals(Order order) {
        double subtotal = order.calculateSubtotal();
        double discount = order.calculateDiscount();
        double total = order.calculateTotal();

        System.out.println("Subtotal: R$" + subtotal);
        System.out.println("Desconto: R$" + discount);
        System.out.println("Total final: R$" + total);
    }
}

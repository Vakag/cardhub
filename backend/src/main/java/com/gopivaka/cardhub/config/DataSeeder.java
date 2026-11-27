package com.gopivaka.cardhub.config;

import com.gopivaka.cardhub.model.Card;
import com.gopivaka.cardhub.model.Transaction;
import com.gopivaka.cardhub.repository.CardRepository;
import com.gopivaka.cardhub.repository.TransactionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Seeds demo data so the app is useful the moment it starts.
 * Only runs on the default (H2) profile — never against a real database.
 */
@Component
@Profile("!prod")
public class DataSeeder implements CommandLineRunner {

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;

    public DataSeeder(CardRepository cardRepository, TransactionRepository transactionRepository) {
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public void run(String... args) {
        if (cardRepository.count() > 0) {
            return;
        }

        Card everyday = cardRepository.save(new Card(
                "Gopi Vaka", "4242", "Visa",
                new BigDecimal("12000.00"), new BigDecimal("0.00")));
        Card travel = cardRepository.save(new Card(
                "Gopi Vaka", "1005", "Mastercard",
                new BigDecimal("8000.00"), new BigDecimal("0.00")));
        Card business = cardRepository.save(new Card(
                "Gopi Vaka", "3005", "American Express",
                new BigDecimal("20000.00"), new BigDecimal("0.00")));

        LocalDateTime now = LocalDateTime.now();

        addTx(everyday, "Whole Foods Market", "Groceries", "86.42", Transaction.Type.DEBIT, now.minusDays(1));
        addTx(everyday, "Shell Gas Station", "Fuel", "52.10", Transaction.Type.DEBIT, now.minusDays(2));
        addTx(everyday, "Netflix", "Entertainment", "15.99", Transaction.Type.DEBIT, now.minusDays(4));
        addTx(everyday, "Amazon.com", "Shopping", "129.99", Transaction.Type.DEBIT, now.minusDays(6));
        addTx(everyday, "Payment received — thank you", "Payment", "300.00", Transaction.Type.CREDIT, now.minusDays(8));
        addTx(everyday, "Chipotle", "Dining", "18.75", Transaction.Type.DEBIT, now.minusDays(9));

        addTx(travel, "Delta Air Lines", "Travel", "342.00", Transaction.Type.DEBIT, now.minusDays(3));
        addTx(travel, "Marriott Hotels", "Travel", "489.50", Transaction.Type.DEBIT, now.minusDays(5));
        addTx(travel, "Uber", "Transport", "27.35", Transaction.Type.DEBIT, now.minusDays(5));

        addTx(business, "AWS", "Software", "214.18", Transaction.Type.DEBIT, now.minusDays(2));
        addTx(business, "GitHub", "Software", "21.00", Transaction.Type.DEBIT, now.minusDays(7));
        addTx(business, "Office Depot", "Office Supplies", "64.29", Transaction.Type.DEBIT, now.minusDays(11));

        // Keep each card's balance in sync with its transactions.
        for (Card card : cardRepository.findAll()) {
            BigDecimal balance = transactionRepository.findByCardIdOrderByTransactionDateDesc(card.getId())
                    .stream()
                    .map(tx -> tx.getType() == Transaction.Type.DEBIT
                            ? tx.getAmount()
                            : tx.getAmount().negate())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            card.setCurrentBalance(balance);
            cardRepository.save(card);
        }
    }

    private void addTx(Card card, String description, String category, String amount,
                       Transaction.Type type, LocalDateTime date) {
        transactionRepository.save(new Transaction(
                card, description, category, new BigDecimal(amount), type, date));
    }
}

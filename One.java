package practice;

import java.util.Scanner;
import java.util.List;
import java.util.LinkedList;
import java.util.function.Supplier;
import java.util.InputMismatchException;

public class One {
    public static void main(String[] Args) {
        BlackJack blackjack = new BlackJack();
        blackjack.setChip();
    }
}

class BlackJack {
    Scanner sc = new Scanner(System.in);
    int chip;
    int bet;
    int gameNumber = 1;
    int dealerPoint = 0;
    int playerPoint = 0;
    boolean dealerHas11 = false;
    boolean playerHas11 = false;
    String dealerSide = """
            Dealer Card
            """;
    String playerSide = """
            Player Card
            """;
    List<String> removedCards = new LinkedList<>();
    List<String> cards = new LinkedList<>(List.of(
            "A ", "2 ", "3 ", "4 ", "5 ", "6 ", "7 ", "8 ", "9 ", "10 ", "J ", "Q ", "K ",
            "A ", "2 ", "3 ", "4 ", "5 ", "6 ", "7 ", "8 ", "9 ", "10 ", "J ", "Q ", "K ",
            "A ", "2 ", "3 ", "4 ", "5 ", "6 ", "7 ", "8 ", "9 ", "10 ", "J ", "Q ", "K ",
            "A ", "2 ", "3 ", "4 ", "5 ", "6 ", "7 ", "8 ", "9 ", "10 ", "J ", "Q ", "K "
    ));

    Supplier<String> dealerCard = () -> {
        String card = cards.remove((int)(Math.random()*cards.size()));
        switch (card) {
            case "A " -> {
                if (dealerPoint <= 10) {
                    dealerPoint += 11;
                    dealerHas11 = true;
                } else dealerPoint += 1;
            }
            case "2 " -> dealerPoint += 2;
            case "3 " -> dealerPoint += 3;
            case "4 " -> dealerPoint += 4;
            case "5 " -> dealerPoint += 5;
            case "6 " -> dealerPoint += 6;
            case "7 " -> dealerPoint += 7;
            case "8 " -> dealerPoint += 8;
            case "9 " -> dealerPoint += 9;
            case "10 ", "J ", "Q ", "K " -> dealerPoint += 10;
        }
        removedCards.add(card);
        return card;
    };
    Supplier<String> playerCard = () -> {
        String card = cards.remove((int)(Math.random()*cards.size()));
        switch (card) {
            case "A " -> {
                if (playerPoint <= 10) {
                    playerPoint += 11;
                    playerHas11 = true;
                } else playerPoint += 1;
            }
            case "2 " -> playerPoint += 2;
            case "3 " -> playerPoint += 3;
            case "4 " -> playerPoint += 4;
            case "5 " -> playerPoint += 5;
            case "6 " -> playerPoint += 6;
            case "7 " -> playerPoint += 7;
            case "8 " -> playerPoint += 8;
            case "9 " -> playerPoint += 9;
            case "10 ", "J ", "Q ", "K " -> playerPoint += 10;
        }
        removedCards.add(card);
        return card;
    };

    void setChip() {
        System.out.print("Enter the number of chips to start with: ");
        try {
            chip = sc.nextInt();
            if (chip < 1) {
                System.out.println("Number must be above 0");
                setChip();
            } else if (chip >= 1000000000) {
                System.out.println("Number must be below 1,000,000,000");
                setChip();
            } else setBet();
        } catch (InputMismatchException e) {
            System.out.println("Invalid Input / Choose a number below 1,000,000,000 above 0");
            sc.nextLine();
            setChip();
        }
    }
    void setBet() {
        System.out.print("enter the bet: ");
        try {
            bet = sc.nextInt();
            if (bet < 1) {
                System.out.println("Bet can't be under 1");
                setBet();
            } else if (bet > chip) {
                System.out.println("Bet can't be higher than the number of chips you have");
                setBet();
            } else start();
        } catch (InputMismatchException e) {
            System.out.println("Invalid Input");
            sc.nextLine();
            setBet();
        }
    }

    void start() {
        if (chip < bet) {
            System.out.println("remaining chips are less than the bet");
            setBet();
        } else {
            chip -= bet;
            System.out.printf("\nGame #%d\n", gameNumber);
            gameNumber++;
            dealerSide = dealerSide.concat(dealerCard.get()).concat(dealerCard.get());
            playerSide = playerSide.concat(playerCard.get()).concat(playerCard.get());
            System.out.println("\n" + dealerSide);
            System.out.println(playerSide + "\n");
            if (dealerPoint == playerPoint && dealerPoint == 21) {
                chip += bet;
                System.out.println("Draw");
                end();
            } else if (dealerPoint == 21) {
                System.out.println("Dealer BlackJack");
                end();
            } else if (playerPoint == 21) {
                chip += bet * 2;
                System.out.println("Player BlackJack");
                end();
            } else playerChoice();
        }
    }

    void playerChoice() {
        System.out.println("1) hit  2) stand");
        try {
            switch (sc.nextInt()) {
                case 1 -> {
                    playerSide = playerSide.concat(playerCard.get());
                    System.out.println("\n" + dealerSide);
                    System.out.println(playerSide + "\n");
                    if (playerPoint < 21) {
                        playerChoice();
                    } else if (playerPoint == 21) {
                        chip += bet * 2;
                        System.out.println("Player BlackJack");
                        end();
                    } else {
                        if (playerHas11) {
                            playerPoint -= 10;
                            playerHas11 = false;
                            playerChoice();
                        } else {
                            System.out.println("Player Busted");
                            end();
                        }
                    }
                }
                case 2 -> {
                    System.out.println();
                    dealerChoice();
                }
                default -> {
                    System.out.println("Choose a number between 1 and 2");
                    playerChoice();
                }
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid Input / Choose a number between 1 and 2");
            sc.nextLine();
            playerChoice();
        }
    }
    void dealerChoice() {
        if (dealerPoint <= 16) {
            do {
                dealerSide = dealerSide.concat(dealerCard.get());
                System.out.println(dealerSide);
                System.out.println(playerSide + "\n");
            } while (dealerPoint <= 16);
        }
        if (dealerPoint < 21) {
            if (dealerPoint < playerPoint) {
                chip += bet*2;
                System.out.println("Player Win");
                end();
            } else if (dealerPoint == playerPoint) {
                chip += bet;
                System.out.println("Draw");
                end();
            } else {
                System.out.println("Dealer Win");
                end();
            }
        } else if (dealerPoint == 21) {
            System.out.println("Dealer BlackJack");
            end();
        } else {
            if (dealerHas11) {
                dealerPoint -= 10;
                dealerHas11 = false;
                dealerChoice();
            } else {
                chip += bet*2;
                System.out.println("Dealer Busted");
                end();
            }
        }
    }

    void end() {
        if (chip == 0) {
            System.out.println("You have 0 chips");
            System.out.println("Closing the Game");
        } else if (chip >= 1000000000) {
            System.out.println("You have more than 999,999,999 chips");
            System.out.println("Congrats! Closing the game");
        } else {
            dealerPoint = 0;
            playerPoint = 0;
            dealerHas11 = false;
            playerHas11 = false;
            dealerSide = """
            Dealer Card
            """;
            playerSide = """
            Player Card
            """;
            cards.addAll(removedCards);
            removedCards.clear();
            System.out.printf("You have %d chips\n", chip);
            System.out.println("1) continue  2) change bet  3) exit");
            try {
                switch (sc.nextInt()) {
                    case 1 -> start();
                    case 2 -> setBet();
                    case 3 -> System.out.println("Exiting the Game");
                    default -> {
                        System.out.println("Choose a number between 1, 2, 3");
                        end();
                    }
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid Input / Choose a number between 1, 2, 3");
                sc.nextLine();
                end();
            }
        }
        sc.close();
    }
}
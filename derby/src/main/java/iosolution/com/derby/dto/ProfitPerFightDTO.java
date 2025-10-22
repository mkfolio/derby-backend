package iosolution.com.derby.dto;

import java.math.BigDecimal;

public class ProfitPerFightDTO {

    private String fightNumber; // String type for fightNumber
    private BigDecimal totalBets; // BigDecimal type for totalBets
    private BigDecimal winnersProfit; // BigDecimal type for winnersProfit
    private BigDecimal plasada; // BigDecimal type for plasada
    private BigDecimal profit; // BigDecimal type for profit

    public ProfitPerFightDTO(String fightNumber, BigDecimal totalBets, BigDecimal winnersProfit, BigDecimal plasada, BigDecimal profit) {
        this.fightNumber = fightNumber;
        this.totalBets = totalBets;
        this.winnersProfit = winnersProfit;
        this.plasada = plasada;
        this.profit = profit;
    }

    public String getFightNumber() {
        return fightNumber;
    }

    public void setFightNumber(String fightNumber) {
        this.fightNumber = fightNumber;
    }

    public BigDecimal getTotalBets() {
        return totalBets;
    }

    public void setTotalBets(BigDecimal totalBets) {
        this.totalBets = totalBets;
    }

    public BigDecimal getWinnersProfit() {
        return winnersProfit;
    }

    public void setWinnersProfit(BigDecimal winnersProfit) {
        this.winnersProfit = winnersProfit;
    }

    public BigDecimal getPlasada() {
        return plasada;
    }

    public void setPlasada(BigDecimal plasada) {
        this.plasada = plasada;
    }

    public BigDecimal getProfit() {
        return profit;
    }

    public void setProfit(BigDecimal profit) {
        this.profit = profit;
    }
}

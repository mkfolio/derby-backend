package iosolution.com.derby.service;

import iosolution.com.derby.entity.Fights;
import iosolution.com.derby.entity.transaction.Plasada;
import iosolution.com.derby.repository.FightsRepository;
import iosolution.com.derby.repository.transaction.PlasadaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PayoutCalculationService {

    @Autowired
    private PlasadaRepository plasadaRepository;

    @Autowired
    private FightsRepository fightsRepository;

    public void calculateTotalPlasadaAmountAndWinnerAmount(Fights fights){


    }

    public void calculatePayout(Fights fights){
        BigDecimal meron = fights.getFightMeronAmount();
        BigDecimal wala = fights.getFightWalaAmount();
        BigDecimal currentPlasada = fights.getCurrentPlasada();
        BigDecimal calculationPayout;
        BigDecimal twoHundred = new BigDecimal("200");
        BigDecimal oneHundred = new BigDecimal("100");

        //Plasada plasada = plasadaRepository.findById(1).orElseThrow();
        //BigDecimal _plasada = plasada.getPlasadaAmount();

        if(meron.compareTo(wala) > 0){
            calculationPayout = (meron.subtract(wala)).multiply(oneHundred).divide(meron, RoundingMode.HALF_UP);
            BigDecimal meronFirstRoundUp = (twoHundred.subtract(currentPlasada).subtract(calculationPayout));
            BigDecimal meronSecondRoundUp = customRound(meronFirstRoundUp);
            fights.setFightMeronPayout(meronSecondRoundUp);

            BigDecimal walaFirstRoundUp = (twoHundred.subtract(currentPlasada).add(calculationPayout));
            BigDecimal walaSecondRoundUp = customRound(walaFirstRoundUp);
            fights.setFightWalaPayout(walaSecondRoundUp);

            fightsRepository.save(fights);
        }
        else {
            calculationPayout = (wala.subtract(meron)).multiply(oneHundred).divide(wala, RoundingMode.HALF_UP);
            fights.setFightWalaPayout(customRound(twoHundred.subtract(currentPlasada).subtract(calculationPayout)));
            fights.setFightMeronPayout(customRound(twoHundred.subtract(currentPlasada).add(calculationPayout)));

            fightsRepository.save(fights);
        }
    }

    private BigDecimal customRound(BigDecimal value) {
        BigDecimal roundedValue = value.setScale(1, RoundingMode.HALF_UP); // First, round to one decimal place
        BigDecimal decimalPart = roundedValue.remainder(BigDecimal.ONE); // Get the decimal part

        if (decimalPart.compareTo(new BigDecimal("0.05")) >= 0) {
            // If the decimal part is 0.05 or higher, round up to the nearest 0.1
            return roundedValue.setScale(1, RoundingMode.UP);
        } else {
            // Otherwise, round down to the nearest 0.1
            return roundedValue.setScale(1, RoundingMode.DOWN);
        }
    }

}

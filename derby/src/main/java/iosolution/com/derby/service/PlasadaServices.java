package iosolution.com.derby.service;

import iosolution.com.derby.entity.transaction.Plasada;
import iosolution.com.derby.repository.transaction.PlasadaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class PlasadaServices {

    @Autowired
    private PlasadaRepository plasadaRepository;

//    public Optional<Plasada> getPlasada(int id){
//        return plasadaRepository.findById(id);
//    }

    public Optional<Plasada> getPlasada(){
        return plasadaRepository.findById(1);
    }

    public void editPlasada(BigDecimal percent){
        Plasada plasada = plasadaRepository.findById(1).orElseThrow();

        plasada.setPlasadaAmount(percent);
        plasadaRepository.save(plasada);
    }


}

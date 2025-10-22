package iosolution.com.derby.service.admin;

import iosolution.com.derby.dto.UserDTO;
import iosolution.com.derby.entity.MinPayout;
import iosolution.com.derby.entity.transaction.Plasada;
import iosolution.com.derby.entity.user.Users;
import iosolution.com.derby.repository.MinPayoutRepository;
import iosolution.com.derby.repository.transaction.PlasadaRepository;
import iosolution.com.derby.repository.user.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AdminServices {

    @Autowired
    private PlasadaRepository plasadaRepository;

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private MinPayoutRepository minPayoutRepository;

    public Optional<Plasada> getPlasada(int plasadaId){
        return plasadaRepository.findById(plasadaId);
    }

    public void updatePlasada(int plasadaId, BigDecimal plasadaAmount){
        Plasada _plasada = plasadaRepository.findById(plasadaId).orElseThrow();

        _plasada.setPlasadaAmount(plasadaAmount);
        plasadaRepository.save(_plasada);

    }

    public List<UserDTO> getAllUsers() {
        return usersRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private UserDTO convertToDto(Users user) {
        UserDTO dto = new UserDTO();
        dto.setUserId(user.getUserId());
        dto.setUsername(user.getUsername());
        dto.setActive(user.isActive());
        dto.setName(user.getName());
        dto.setRegistrationDate(user.getRegistrationDate());
        dto.setUserTypeName(user.getUserTypeId().getUserTypeName());
        return dto;
    }

    public Optional<MinPayout> getMinPayout(){
        return minPayoutRepository.findById(1);
    }

    public void updateMinPayout(BigDecimal _minPayout){
        MinPayout minPayout = minPayoutRepository.findById(1).orElseThrow();

        minPayout.setMinPayout(_minPayout);
        minPayoutRepository.save(minPayout);
    }

}

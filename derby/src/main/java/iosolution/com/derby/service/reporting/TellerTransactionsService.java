package iosolution.com.derby.service.reporting;

import iosolution.com.derby.entity.reporting.TellerTransactions;
import iosolution.com.derby.repository.reporting.TellerTransactionsRepository;
import iosolution.com.derby.repository.reporting.TellerTransactionsTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TellerTransactionsService {

    @Autowired
    private TellerTransactionsRepository tellerTransactionsRepository;

    @Autowired
    private TellerTransactionsTypeRepository tellerTransactionsTypeRepository;

    public List<TellerTransactions> findAll(){
        return tellerTransactionsRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    public List<TellerTransactions> findByEventId(int eventId){
        return tellerTransactionsRepository.findAllByEventIdOrderByIdDesc(eventId);
    }

    public TellerTransactions findByTransactionId(int transactionId){
        return tellerTransactionsRepository.findByTransactionId(transactionId);
    }

}

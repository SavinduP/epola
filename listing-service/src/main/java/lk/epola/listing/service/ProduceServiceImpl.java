package lk.epola.listing.service;

import lk.epola.listing.dto.ProduceResponse;
import lk.epola.listing.repository.ProduceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProduceServiceImpl implements ProduceService {

    private final ProduceRepository produce;

    public ProduceServiceImpl(ProduceRepository produce) {
        this.produce = produce;
    }

    @Override
    public List<ProduceResponse> catalog() {
        return produce.findAllByOrderByNameAsc().stream().map(ProduceResponse::from).toList();
    }
}

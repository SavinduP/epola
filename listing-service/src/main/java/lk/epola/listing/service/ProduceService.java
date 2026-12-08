package lk.epola.listing.service;

import lk.epola.listing.dto.ProduceResponse;

import java.util.List;

public interface ProduceService {

    List<ProduceResponse> catalog();
}

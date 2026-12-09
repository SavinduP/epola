package lk.epola.listing.dto;

import lk.epola.listing.model.Produce;

public record ProduceResponse(Long id, String name, String category, String icon) {

    public static ProduceResponse from(Produce p) {
        return new ProduceResponse(p.getId(), p.getName(), p.getCategory().name(), p.getIcon());
    }
}

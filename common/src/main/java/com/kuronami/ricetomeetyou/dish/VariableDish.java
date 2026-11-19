package com.kuronami.ricetomeetyou.dish;

import java.util.List;

public record VariableDish(String id, String vessel, List<NamingRule> namingRules) {

    public VariableDish {
        namingRules = List.copyOf(namingRules);
    }
}

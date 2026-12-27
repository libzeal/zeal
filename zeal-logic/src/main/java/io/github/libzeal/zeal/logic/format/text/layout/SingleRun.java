package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.Set;

sealed interface SingleRun extends Run permits FlowingRun, WholeRun, FixedRun {

    SingleRun withRoles(Set<Role> roles);
}

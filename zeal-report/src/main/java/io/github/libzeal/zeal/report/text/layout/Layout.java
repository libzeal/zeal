package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.text.block.Block;

public interface Layout {

    Block arrange(Evaluation evaluation);

    Block arrangeFailure(FailedAssertion failure);
}

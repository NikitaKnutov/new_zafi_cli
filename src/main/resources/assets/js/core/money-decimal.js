window.MoneyDecimal = (function () {
    var FIAT_SCALE = 2;
    var CRYPTO_SCALE = 8;
    var DIVISION_SCALE = 16;
    var PERCENT_SCALE = 8;
    var COMMISSION_RATE = "0";

    function repeatZero(count) {
        return new Array(count + 1).join("0");
    }

    function pow10(scale) {
        var factor = BigInt(1);
        var ten = BigInt(10);
        for (var i = 0; i < scale; i++) {
            factor *= ten;
        }
        return factor;
    }

    function stripGroupingSpaces(value) {
        return String(value).replace(/[\s\u00A0\u202F]/g, "");
    }

    function expandExponential(value) {
        var text = stripGroupingSpaces(value).trim();
        var match = text.match(/^([+-]?)(\d+(?:\.\d+)?)[eE]([+-]?\d+)$/);
        if (!match) {
            return text;
        }

        var sign = match[1] === "-" ? "-" : "";
        var mantissa = match[2];
        var exponent = parseInt(match[3], 10);
        var parts = mantissa.split(".");
        var integer = parts[0];
        var fraction = parts[1] || "";
        var digits = integer + fraction;
        var decimalIndex = integer.length + exponent;

        if (decimalIndex <= 0) {
            return sign + "0." + repeatZero(Math.abs(decimalIndex)) + digits;
        }
        if (decimalIndex >= digits.length) {
            return sign + digits + repeatZero(decimalIndex - digits.length);
        }
        return sign + digits.slice(0, decimalIndex) + "." + digits.slice(decimalIndex);
    }

    function normalizeDecimalText(value) {
        var text = expandExponential(value);
        if (text === "" || text === "-") {
            return "0";
        }

        var sign = "";
        if (text.charAt(0) === "-") {
            sign = "-";
            text = text.slice(1);
        } else if (text.charAt(0) === "+") {
            text = text.slice(1);
        }

        var commaCount = (text.match(/,/g) || []).length;
        if (text.indexOf(".") === -1) {
            text = commaCount === 1 ? text.replace(",", ".") : text.replace(/,/g, "");
        } else {
            text = text.replace(/,/g, "");
            var decimalSeparatorIndex = text.lastIndexOf(".");
            var integer = text.slice(0, decimalSeparatorIndex).replace(/\./g, "");
            var fraction = text.slice(decimalSeparatorIndex + 1).replace(/\./g, "");
            text = integer + "." + fraction;
        }

        if (text.charAt(0) === ".") {
            text = "0" + text;
        }
        return sign + text;
    }

    function Decimal(coefficient, scale) {
        this.coefficient = coefficient;
        this.scale = scale;
    }

    function decimal(value) {
        if (value instanceof Decimal) {
            return value;
        }
        if (value === null || value === undefined || value === "") {
            return new Decimal(BigInt(0), 0);
        }
        if (typeof value === "bigint") {
            return new Decimal(value, 0);
        }

        var normalized = normalizeDecimalText(value);
        var negative = normalized.charAt(0) === "-";
        var unsigned = negative ? normalized.slice(1) : normalized;
        var match = unsigned.match(/^(\d*)(?:\.(\d*))?$/);
        if (!match) {
            return new Decimal(BigInt(0), 0);
        }

        var integer = (match[1] || "0").replace(/^0+(?=\d)/, "") || "0";
        var fraction = match[2] || "";
        var coefficient = BigInt((integer + fraction) || "0");
        return new Decimal(negative ? -coefficient : coefficient, fraction.length);
    }

    function divideHalfUp(numerator, denominator) {
        if (denominator === BigInt(0)) {
            throw new Error("Cannot divide by zero");
        }

        var negative = (numerator < BigInt(0)) !== (denominator < BigInt(0));
        var absoluteNumerator = numerator < BigInt(0) ? -numerator : numerator;
        var absoluteDenominator = denominator < BigInt(0) ? -denominator : denominator;
        var quotient = absoluteNumerator / absoluteDenominator;
        var remainder = absoluteNumerator % absoluteDenominator;

        if (remainder * BigInt(2) >= absoluteDenominator) {
            quotient += BigInt(1);
        }
        return negative ? -quotient : quotient;
    }

    Decimal.prototype.align = function (other) {
        var right = decimal(other);
        var scale = Math.max(this.scale, right.scale);
        return {
            left: this.coefficient * pow10(scale - this.scale),
            right: right.coefficient * pow10(scale - right.scale),
            scale: scale
        };
    };

    Decimal.prototype.add = function (other) {
        var aligned = this.align(other);
        return new Decimal(aligned.left + aligned.right, aligned.scale);
    };

    Decimal.prototype.subtract = function (other) {
        var aligned = this.align(other);
        return new Decimal(aligned.left - aligned.right, aligned.scale);
    };

    Decimal.prototype.multiply = function (other) {
        var right = decimal(other);
        return new Decimal(this.coefficient * right.coefficient, this.scale + right.scale);
    };

    Decimal.prototype.divide = function (other, scale) {
        var right = decimal(other);
        var exponent = scale + right.scale - this.scale;
        var numerator = this.coefficient;
        var denominator = right.coefficient;

        if (exponent >= 0) {
            numerator *= pow10(exponent);
        } else {
            denominator *= pow10(-exponent);
        }
        return new Decimal(divideHalfUp(numerator, denominator), scale);
    };

    Decimal.prototype.round = function (scale) {
        if (scale >= this.scale) {
            return new Decimal(this.coefficient * pow10(scale - this.scale), scale);
        }

        var divisor = pow10(this.scale - scale);
        return new Decimal(divideHalfUp(this.coefficient, divisor), scale);
    };

    Decimal.prototype.abs = function () {
        return new Decimal(this.coefficient < BigInt(0) ? -this.coefficient : this.coefficient, this.scale);
    };

    Decimal.prototype.negate = function () {
        return new Decimal(-this.coefficient, this.scale);
    };

    Decimal.prototype.isPositive = function () {
        return this.coefficient > BigInt(0);
    };

    Decimal.prototype.isZero = function () {
        return this.coefficient === BigInt(0);
    };

    Decimal.prototype.toPlainString = function (scale, minScale) {
        var value = scale === undefined ? this : this.round(scale);
        var fixedScale = scale === undefined ? value.scale : scale;
        var minimumScale = minScale === undefined ? fixedScale : minScale;
        var negative = value.coefficient < BigInt(0);
        var digits = (negative ? -value.coefficient : value.coefficient).toString();

        if (fixedScale === 0) {
            return (negative && value.coefficient !== BigInt(0) ? "-" : "") + digits;
        }

        while (digits.length <= fixedScale) {
            digits = "0" + digits;
        }

        var integer = digits.slice(0, -fixedScale) || "0";
        var fraction = digits.slice(-fixedScale);
        while (fraction.length > minimumScale && fraction.endsWith("0")) {
            fraction = fraction.slice(0, -1);
        }

        var sign = negative && value.coefficient !== BigInt(0) ? "-" : "";
        return sign + integer + (fraction ? "." + fraction : "");
    };

    function addGrouping(value) {
        return value.replace(/\B(?=(\d{3})+(?!\d))/g, ",");
    }

    function formatPlain(value, scale, minScale) {
        if (value === null || value === undefined || value === "") {
            return "";
        }
        return decimal(value).toPlainString(scale, minScale);
    }

    function formatDisplay(value, scale, minScale) {
        var plain = formatPlain(value, scale, minScale);
        var match = String(plain).match(/^(-?)(\d+)(\.\d+)?$/);
        if (!match) {
            return plain;
        }
        return match[1] + addGrouping(match[2]) + (match[3] || "");
    }

    function fiatFee(amount) {
        return decimal(amount).multiply(COMMISSION_RATE).round(FIAT_SCALE);
    }

    function exchange(amount, rate, reverseExchangeRate) {
        var source = decimal(amount);
        var exchangeRate = decimal(rate);
        return reverseExchangeRate
                ? source.divide(exchangeRate, DIVISION_SCALE)
                : source.multiply(exchangeRate);
    }

    function normalizeCommissionSource(currentIsCrypto, targetIsCrypto, requestedCommissionSource) {
        if (!currentIsCrypto && targetIsCrypto) {
            return "CURRENT";
        }
        if (currentIsCrypto && !targetIsCrypto) {
            return "TARGET";
        }
        if (!currentIsCrypto && !targetIsCrypto) {
            return requestedCommissionSource || "TARGET";
        }
        return null;
    }

    function calculateConversionResult(options) {
        var sourceAmount = decimal(options.currentSum);
        var rate = decimal(options.exchangeRate);
        var currentIsCrypto = !!options.currentIsCrypto;
        var targetIsCrypto = !!options.targetIsCrypto;
        var targetScale = targetIsCrypto ? CRYPTO_SCALE : FIAT_SCALE;
        var commissionSource = normalizeCommissionSource(
                currentIsCrypto,
                targetIsCrypto,
                options.commissionSource);

        if (!sourceAmount.isPositive() || !rate.isPositive() || commissionSource === null) {
            return null;
        }

        if (commissionSource === "CURRENT") {
            var currentFee = fiatFee(sourceAmount);
            var netSource = sourceAmount.subtract(currentFee);
            return {
                resultSum: exchange(netSource, rate, !!options.reverseExchangeRate).round(targetScale),
                commissionSum: currentFee,
                commissionSource: "CURRENT"
            };
        }

        var grossTarget = exchange(sourceAmount, rate, !!options.reverseExchangeRate);
        var targetFee = fiatFee(grossTarget);
        return {
            resultSum: grossTarget.subtract(targetFee).round(targetScale),
            commissionSum: targetFee,
            commissionSource: "TARGET"
        };
    }

    function calculateCommissionFromPercent(baseSum, percent, scale) {
        return decimal(baseSum).multiply(percent).divide("100", scale);
    }

    function calculatePercentFromCommission(baseSum, commissionSum) {
        var base = decimal(baseSum);
        if (!base.isPositive()) {
            return decimal("0");
        }
        return decimal(commissionSum).multiply("100").divide(base, PERCENT_SCALE);
    }

    function isDebitType(typeTitle) {
        var value = String(typeTitle || "").trim();
        return value === "Приход" || value === "DEBIT";
    }

    function isCreditType(typeTitle) {
        var value = String(typeTitle || "").trim();
        return value === "Уход" || value === "CREDIT";
    }

    function calculateOutputTotals(options) {
        var scale = options.scale;
        var debitSum = decimal("0");
        var creditSum = decimal("0");
        var brokerageCommission = decimal("0");
        var otherCommission = decimal("0");

        (options.rows || []).forEach(function (row) {
            var rowSum = decimal(row.sum);
            if (isDebitType(row.typeTitle)) {
                debitSum = debitSum.add(rowSum);
                if (row.brokersCommission) {
                    brokerageCommission = brokerageCommission.add(rowSum);
                } else {
                    otherCommission = otherCommission.add(rowSum);
                }
            } else if (isCreditType(row.typeTitle)) {
                creditSum = creditSum.add(rowSum);
                if (row.brokersCommission) {
                    brokerageCommission = brokerageCommission.subtract(rowSum);
                } else {
                    otherCommission = otherCommission.subtract(rowSum);
                }
            }
        });

        var roundedBrokerage = brokerageCommission.abs().round(scale);
        var roundedOther = otherCommission.abs().round(scale);
        var roundedDebit = debitSum.abs().round(scale);
        var roundedCredit = creditSum.abs().round(scale);

        return {
            debitSum: roundedDebit,
            creditSum: roundedCredit,
            brokerageCommission: roundedBrokerage,
            otherCommission: roundedOther,
            totalCommission: roundedBrokerage.add(roundedOther).round(scale),
            totalSum: decimal(options.baseSum).subtract(roundedCredit).add(roundedDebit).round(scale)
        };
    }

    return {
        of: decimal,
        formatPlain: formatPlain,
        formatDisplay: formatDisplay,
        calculateConversionResult: calculateConversionResult,
        calculateCommissionFromPercent: calculateCommissionFromPercent,
        calculatePercentFromCommission: calculatePercentFromCommission,
        calculateOutputTotals: calculateOutputTotals
    };
}());

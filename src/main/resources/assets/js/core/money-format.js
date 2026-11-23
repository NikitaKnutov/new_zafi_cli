window.MoneyFormat = (function () {
    function stripGroupingSpaces(value) {
        return String(value).replace(/[\s\u00A0\u202F]/g, "");
    }

    function expandExponential(value) {
        var match = stripGroupingSpaces(value).trim().match(/^([+-]?)(\d+(?:\.\d+)?)[eE]([+-]?\d+)$/);
        if (!match) {
            return stripGroupingSpaces(value).trim();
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

    function repeatZero(count) {
        return new Array(count + 1).join("0");
    }

    function incrementNumericString(value) {
        var result = "";
        var carry = 1;

        for (var i = value.length - 1; i >= 0; i--) {
            var digit = value.charCodeAt(i) - 48 + carry;
            if (digit === 10) {
                result = "0" + result;
                carry = 1;
            } else {
                result = String(digit) + result;
                carry = 0;
            }
        }

        return carry ? "1" + result : result;
    }

    function normalizeDecimal(value) {
        var decimal = expandExponential(value);
        var sign = "";
        if (decimal.charAt(0) === "-") {
            sign = "-";
            decimal = decimal.slice(1);
        }

        var commaCount = (decimal.match(/,/g) || []).length;
        if (decimal.indexOf(".") === -1) {
            return sign + (commaCount === 1 ? decimal.replace(",", ".") : decimal.replace(/,/g, ""));
        }

        decimal = decimal.replace(/,/g, "");
        var decimalSeparatorIndex = decimal.lastIndexOf(".");
        if (decimalSeparatorIndex < 0) {
            return sign + decimal;
        }

        var integer = decimal.slice(0, decimalSeparatorIndex).replace(/\./g, "");
        var fraction = decimal.slice(decimalSeparatorIndex + 1).replace(/\./g, "");
        return sign + integer + "." + fraction;
    }

    function addGrouping(value) {
        return value.replace(/\B(?=(\d{3})+(?!\d))/g, ",");
    }

    function formatPlainDecimal(value, scale, minScale) {
        minScale = minScale === undefined ? scale : minScale;
        var decimal = normalizeDecimal(value);
        var match = decimal.match(/^(-?)(\d*)(?:\.(\d*))?$/);
        if (!match || decimal === "" || decimal === "-") {
            return value;
        }

        var sign = match[1];
        var integer = (match[2] || "0").replace(/^0+(?=\d)/, "");
        var fraction = match[3] || "";
        var fixedFraction = fraction.slice(0, scale);
        while (fixedFraction.length < scale) {
            fixedFraction += "0";
        }

        if ((fraction[scale] || "0") >= "5") {
            var combined = (integer + fixedFraction).replace(/^0+/, "") || "0";
            var rounded = incrementNumericString(combined);
            while (rounded.length < integer.length + scale) {
                rounded = "0" + rounded;
            }
            integer = scale ? rounded.slice(0, -scale) || "0" : rounded;
            fixedFraction = scale ? rounded.slice(-scale) : "";
        }
        while (fixedFraction.length > minScale && fixedFraction.endsWith("0")) {
            fixedFraction = fixedFraction.slice(0, -1);
        }

        var result = integer + (fixedFraction ? "." + fixedFraction : "");
        return /^0(?:\.0+)?$/.test(result) ? result : sign + result;
    }

    function formatDecimal(value, scale, minScale) {
        var plain = formatPlainDecimal(value, scale, minScale);
        var match = String(plain).match(/^(-?)(\d+)(\.\d+)?$/);
        if (!match) {
            return plain;
        }
        return match[1] + addGrouping(match[2]) + (match[3] || "");
    }

    function parseDecimal(value) {
        var decimal = normalizeDecimal(value);
        var number = Number(decimal);
        return isNaN(number) ? 0 : number;
    }

    function normalizeForSubmit(input, scale, minScale) {
        if (input.val()) {
            input.val(formatPlainDecimal(input.val(), scale, minScale));
        }
    }

    function bindInput(selector, scale, minScale) {
        $(function () {
            var inputs = $(selector);
            if (!inputs.length) {
                return;
            }

            inputs.each(function () {
                var input = $(this);

                if (input.val()) {
                    input.val(formatDecimal(input.val(), scale, minScale));
                }

                input.on("keydown", function (event) {
                    if (["e", "E", "+", "-"].indexOf(event.key) !== -1) {
                        event.preventDefault();
                    }
                });
                input.on("blur change", function () {
                    if (input.val()) {
                        input.val(formatDecimal(input.val(), scale, minScale));
                    }
                });
                input.closest("form").each(function () {
                    this.addEventListener("submit", function () {
                        normalizeForSubmit(input, scale, minScale);
                    }, true);
                });
            });
        });
    }

    return {
        formatDecimal: formatDecimal,
        formatPlainDecimal: formatPlainDecimal,
        parseDecimal: parseDecimal,
        normalizeForSubmit: normalizeForSubmit,
        bindInput: bindInput
    };
}());

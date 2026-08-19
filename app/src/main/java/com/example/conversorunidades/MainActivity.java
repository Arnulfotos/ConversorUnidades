package com.example.conversorunidades;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.conversorunidades.databinding.ActivityMainBinding;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private boolean conversionInvertida = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        configurarSpinner();
        configurarBotones();

        if (savedInstanceState != null) {
            restaurarEstado(savedInstanceState);
        }
    }

    /**
     * Configura el comportamiento del Spinner
     * para actualizar las unidades de conversión.
     */
    private void configurarSpinner() {

        binding.spinnerConversion.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        actualizarUnidades(position);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        // No se requiere ninguna acción.
                    }
                }
        );
    }

    /**
     * Configura los eventos de los botones.
     */
    private void configurarBotones() {

        binding.buttonConvertir.setOnClickListener(v -> convertir());

        binding.buttonLimpiar.setOnClickListener(v -> limpiar());

        binding.switchInvertir.setOnCheckedChangeListener((buttonView, isChecked) -> {
            conversionInvertida = isChecked;

            actualizarUnidades(
                    binding.spinnerConversion.getSelectedItemPosition()
            );
        });
    }

    /**
     * Actualiza las unidades de entrada y salida
     * según el tipo y dirección de conversión.
     */
    private void actualizarUnidades(int position) {

        switch (position) {

            case 0:
                binding.textViewUnidades.setText(
                        conversionInvertida ? "°F → °C" : "°C → °F"
                );
                break;

            case 1:
                binding.textViewUnidades.setText(
                        conversionInvertida ? "Millas → Km" : "Km → Millas"
                );
                break;

            case 2:
                binding.textViewUnidades.setText(
                        conversionInvertida ? "Lb → Kg" : "Kg → Lb"
                );
                break;
        }

        actualizarUnidadEntrada(position);
    }
    /**
     * Valida el valor ingresado y ejecuta la conversión seleccionada
     * en la dirección indicada por el Switch.
     */
    private void convertir() {

        String textoValor = binding.editTextValor
                .getText()
                .toString()
                .trim();

        if (textoValor.isEmpty()) {
            mostrarError("Ingresa un valor.");
            return;
        }

        try {

            double valor = Double.parseDouble(textoValor);
            double resultado;
            String unidadDestino;

            switch (binding.spinnerConversion.getSelectedItemPosition()) {

                case 0:
                    if (conversionInvertida) {
                        resultado = convertirFahrenheitACelsius(valor);
                        unidadDestino = "°C";
                    } else {
                        resultado = convertirCelsiusAFahrenheit(valor);
                        unidadDestino = "°F";
                    }
                    break;

                case 1:
                    if (conversionInvertida) {
                        resultado = convertirMillasAKilometros(valor);
                        unidadDestino = "Km";
                    } else {
                        resultado = convertirKilometrosAMillas(valor);
                        unidadDestino = "Millas";
                    }
                    break;

                case 2:
                    if (conversionInvertida) {
                        resultado = convertirLibrasAKilogramos(valor);
                        unidadDestino = "Kg";
                    } else {
                        resultado = convertirKilogramosALibras(valor);
                        unidadDestino = "Lb";
                    }
                    break;

                default:
                    mostrarError("Selecciona un tipo de conversión.");
                    return;
            }

            mostrarResultado(resultado, unidadDestino);

        } catch (NumberFormatException e) {

            mostrarError("Ingresa un número válido.");
        }
    }

    /** Convierte grados Celsius a grados Fahrenheit. */
    private double convertirCelsiusAFahrenheit(double valor) {
        return (valor * 9 / 5) + 32;
    }

    /** Convierte grados Fahrenheit a grados Celsius. */
    private double convertirFahrenheitACelsius(double valor) {
        return (valor - 32) * 5 / 9;
    }

    /** Convierte kilómetros a millas. */
    private double convertirKilometrosAMillas(double valor) {
        return valor * 0.621371;
    }

    /** Convierte millas a kilómetros. */
    private double convertirMillasAKilometros(double valor) {
        return valor * 1.60934;
    }

    /** Convierte kilogramos a libras. */
    private double convertirKilogramosALibras(double valor) {
        return valor * 2.20462;
    }

    /** Convierte libras a kilogramos. */
    private double convertirLibrasAKilogramos(double valor) {
        return valor * 0.453592;
    }
    /**
     * Muestra el resultado con dos decimales y la unidad de destino.
     */
    private void mostrarResultado(double resultado, String unidad) {

        String resultadoFormateado =
                String.format(Locale.US, "%.2f %s", resultado, unidad);

        binding.textViewResultado.setText(resultadoFormateado);
    }

    /**
     * Muestra un mensaje de error mediante Toast.
     */
    private void mostrarError(String mensaje) {

        Toast.makeText(
                this,
                mensaje,
                Toast.LENGTH_SHORT
        ).show();
    }

    private void limpiar() {

        binding.editTextValor.setText("");
        binding.textViewResultado.setText("--");
        binding.spinnerConversion.setSelection(0);
        binding.switchInvertir.setChecked(false);

        conversionInvertida = false;
    }
    /**
     * Guarda los datos importantes antes de que Android
     * destruya temporalmente la Activity.
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        outState.putString(
                "valor",
                binding.editTextValor.getText().toString()
        );

        outState.putString(
                "resultado",
                binding.textViewResultado.getText().toString()
        );

        outState.putInt(
                "conversion",
                binding.spinnerConversion.getSelectedItemPosition()
        );

        outState.putBoolean(
                "conversionInvertida",
                conversionInvertida
        );
    }

    /**
     * Restaura los datos que estaban visibles antes
     * de que la Activity fuera recreada.
     */
    private void restaurarEstado(Bundle savedInstanceState) {

        String valor = savedInstanceState.getString("valor", "");
        String resultado = savedInstanceState.getString("resultado", "--");
        int conversion = savedInstanceState.getInt("conversion", 0);
        conversionInvertida = savedInstanceState.getBoolean(
                "conversionInvertida",
                false
        );

        binding.switchInvertir.setChecked(conversionInvertida);
        binding.editTextValor.setText(valor);
        binding.textViewResultado.setText(resultado);
        binding.spinnerConversion.setSelection(conversion);
    }

    /**
     * Actualiza la unidad que el usuario debe introducir.
     */
    private void actualizarUnidadEntrada(int position) {

        switch (position) {

            case 0:
                binding.textInputLayoutValor.setSuffixText(
                        conversionInvertida ? "°F" : "°C"
                );
                break;

            case 1:
                binding.textInputLayoutValor.setSuffixText(
                        conversionInvertida ? "Millas" : "Km"
                );
                break;

            case 2:
                binding.textInputLayoutValor.setSuffixText(
                        conversionInvertida ? "Lb" : "kg"
                );
                break;
        }
    }
}
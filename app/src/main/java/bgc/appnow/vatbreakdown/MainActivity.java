package bgc.appnow.vatbreakdown;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextPrice, editTextVat;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textVATBreakdownResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPrice = findViewById(R.id.editTextPrice);
        editTextVat = findViewById(R.id.editTextVat);
        btnCalculate = findViewById(R.id.btnCalculateVatBreakdown);
        btnCopy = findViewById(R.id.btnCopyVatBreakdown);
        btnShare = findViewById(R.id.btnShareVatBreakdown);
        btnReset = findViewById(R.id.btnResetVatBreakdown);
        resultCard = findViewById(R.id.resultCardVatBreakdown);
        textVATBreakdownResult = findViewById(R.id.textVatBreakdownResult);

        resultCard.setVisibility(View.VISIBLE);
        textVATBreakdownResult.setText("VAT, Net & Gross price will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateVATBreakdown();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateVATBreakdown() {
        String priceStr = editTextPrice.getText().toString().trim();
        String vatStr = editTextVat.getText().toString().trim();

        if (priceStr.isEmpty() || vatStr.isEmpty()) {
            Toast.makeText(this, "Enter price and VAT %.", Toast.LENGTH_SHORT).show();
            return;
        }

        double price, vat;
        try {
            price = Double.parseDouble(priceStr.replaceAll("[^0-9.\\-]", ""));
            vat = Double.parseDouble(vatStr.replaceAll("[^0-9.\\-]", ""));
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
            return;
        }

        // If user entered gross price, calculate net and VAT amount:
        // Net = Price / (1 + vat/100)
        // VAT Amount = Price - Net
        // Gross = Price
        double net = price / (1 + vat / 100.0);
        double vatAmount = price - net;
        double gross = price;

        DecimalFormat df = new DecimalFormat("#.######");
        resultText = "VAT amount: " + df.format(vatAmount)
                + "\nGross price: " + df.format(gross)
                + "\nNet price: " + df.format(net);

        textVATBreakdownResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("VATBreakdown Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextPrice.setText("");
        editTextVat.setText("");
        resultText = "";
        textVATBreakdownResult.setText("VAT, Net & Gross price will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
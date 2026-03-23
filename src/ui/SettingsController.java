package ui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import utils.Config;
import java.net.URL;
import java.util.ResourceBundle;

public class SettingsController implements Initializable {

    @FXML
    private TextField cpuThresholdInput;
    @FXML
    private TextField memThresholdInput;
    @FXML
    private TextField diskThresholdInput;
    @FXML
    private Spinner<Integer> refreshRateSpinner;
    @FXML
    private CheckBox procMonCheck;
    @FXML
    private CheckBox netMonCheck;
    @FXML
    private CheckBox dbLogCheck;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Load current config
        cpuThresholdInput.setText(Config.get("cpuThreshold"));
        memThresholdInput.setText(Config.get("memThreshold"));
        diskThresholdInput.setText(Config.get("diskThreshold"));

        // Initial value factory for Spinner must be set in FXML or here.
        // Assuming FXML set factory, we just set value.
        int rate = Config.getInt("refreshRate");
        refreshRateSpinner.getValueFactory().setValue(rate);

        procMonCheck.setSelected(Config.getBoolean("procMonEnabled"));
        netMonCheck.setSelected(Config.getBoolean("netMonEnabled"));
        dbLogCheck.setSelected(Config.getBoolean("dbLogEnabled"));
    }

    @FXML
    private void saveSettings() {
        Config.set("cpuThreshold", cpuThresholdInput.getText());
        Config.set("memThreshold", memThresholdInput.getText());
        Config.set("diskThreshold", diskThresholdInput.getText());
        Config.set("refreshRate", String.valueOf(refreshRateSpinner.getValue()));
        Config.set("procMonEnabled", String.valueOf(procMonCheck.isSelected()));
        Config.set("netMonEnabled", String.valueOf(netMonCheck.isSelected()));
        Config.set("dbLogEnabled", String.valueOf(dbLogCheck.isSelected()));

        Config.save();

        // Notify user? Or just log.
        System.out.println("Settings saved.");
    }
}

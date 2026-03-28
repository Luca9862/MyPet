import 'package:flutter/foundation.dart';
import 'package:hive/hive.dart';

class StepProvider extends ChangeNotifier {
  static const String _boxName = 'steps';
  late Box _box;

  int get steps => _box.get('steps', defaultValue: 0) as int;
  bool get isTracking => _box.get('isTracking', defaultValue: false) as bool;
  int _initialSteps = 0;
  int _sessionSteps = 0;

  int get sessionSteps => _sessionSteps;

  Future<void> init() async {
    _box = await Hive.openBox(_boxName);
  }

  void startTracking(int currentSensorSteps) {
    _initialSteps = currentSensorSteps;
    _sessionSteps = 0;
    _box.put('isTracking', true);
    notifyListeners();
  }

  void updateSteps(int currentSensorSteps) {
    if (!isTracking) return;
    _sessionSteps = currentSensorSteps - _initialSteps;
    final total = (_box.get('steps', defaultValue: 0) as int) + _sessionSteps;
    _box.put('steps', total);
    _initialSteps = currentSensorSteps;
    _sessionSteps = 0;
    notifyListeners();
  }

  void stopTracking(int currentSensorSteps) {
    if (isTracking) {
      updateSteps(currentSensorSteps);
    }
    _box.put('isTracking', false);
    notifyListeners();
  }

  double calculateCalories(String weightStr) {
    final weight = double.tryParse(weightStr) ?? 0;
    return (weight * 0.02) * steps;
  }

  void resetSteps() {
    _box.put('steps', 0);
    _sessionSteps = 0;
    notifyListeners();
  }
}

import 'package:flutter/foundation.dart';
import 'package:hive/hive.dart';
import 'package:uuid/uuid.dart';
import '../models/vaccine.dart';

class VaccineProvider extends ChangeNotifier {
  static const String _boxName = 'vaccines';
  late Box<Vaccine> _box;

  List<Vaccine> get vaccines => _box.values.toList();

  Future<void> init() async {
    _box = await Hive.openBox<Vaccine>(_boxName);
  }

  Future<void> addVaccine({
    required String name,
    required String date,
    String recallDate = '',
  }) async {
    final vaccine = Vaccine(
      id: const Uuid().v4(),
      name: name,
      date: date,
      recallDate: recallDate,
    );
    await _box.add(vaccine);
    notifyListeners();
  }

  Future<void> updateVaccine(Vaccine vaccine) async {
    await vaccine.save();
    notifyListeners();
  }

  Future<void> deleteVaccine(Vaccine vaccine) async {
    await vaccine.delete();
    notifyListeners();
  }
}

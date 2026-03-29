import 'package:flutter/foundation.dart';
import 'package:hive/hive.dart';
import 'package:uuid/uuid.dart';
import '../models/visit.dart';

class VisitProvider extends ChangeNotifier {
  static const String _boxName = 'visits';
  late Box<Visit> _box;

  List<Visit> get visits => _box.values.toList();

  Future<void> init() async {
    _box = await Hive.openBox<Visit>(_boxName);
  }

  Future<void> addVisit({
    required String description,
    required String date,
  }) async {
    final visit = Visit(
      id: const Uuid().v4(),
      description: description,
      date: date,
    );
    await _box.add(visit);
    notifyListeners();
  }

  Future<void> updateVisit(Visit visit) async {
    await visit.save();
    notifyListeners();
  }

  Future<void> deleteVisit(Visit visit) async {
    await visit.delete();
    notifyListeners();
  }
}

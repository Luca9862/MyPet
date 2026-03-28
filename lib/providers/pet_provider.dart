import 'dart:io';
import 'package:flutter/foundation.dart';
import 'package:hive/hive.dart';
import 'package:image_picker/image_picker.dart';
import 'package:path_provider/path_provider.dart';
import '../models/pet.dart';

class PetProvider extends ChangeNotifier {
  static const String _boxName = 'pet';
  late Box<Pet> _box;

  Pet? get pet {
    if (_box.isEmpty) return null;
    return _box.getAt(0);
  }

  Future<void> init() async {
    _box = await Hive.openBox<Pet>(_boxName);
  }

  Future<void> savePet(Pet pet) async {
    if (_box.isEmpty) {
      await _box.add(pet);
    } else {
      final existing = _box.getAt(0)!;
      existing.name = pet.name;
      existing.birthday = pet.birthday;
      existing.weight = pet.weight;
      existing.height = pet.height;
      existing.chipNumber = pet.chipNumber;
      existing.gender = pet.gender;
      existing.breed = pet.breed;
      if (pet.imagePath != null) {
        existing.imagePath = pet.imagePath;
      }
      await existing.save();
    }
    notifyListeners();
  }

  Future<void> updateImage(XFile image) async {
    final dir = await getApplicationDocumentsDirectory();
    final savedImage = await File(image.path)
        .copy('${dir.path}/pet_image.jpg');

    if (_box.isNotEmpty) {
      final existing = _box.getAt(0)!;
      existing.imagePath = savedImage.path;
      await existing.save();
      notifyListeners();
    }
  }

  Future<void> deletePet() async {
    if (_box.isNotEmpty) {
      final pet = _box.getAt(0)!;
      if (pet.imagePath != null) {
        final file = File(pet.imagePath!);
        if (await file.exists()) {
          await file.delete();
        }
      }
      await _box.clear();
      notifyListeners();
    }
  }
}

import 'package:hive/hive.dart';

part 'pet.g.dart';

@HiveType(typeId: 0)
class Pet extends HiveObject {
  @HiveField(0)
  String name;

  @HiveField(1)
  String birthday;

  @HiveField(2)
  String weight;

  @HiveField(3)
  String height;

  @HiveField(4)
  String chipNumber;

  @HiveField(5)
  String gender;

  @HiveField(6)
  String breed;

  @HiveField(7)
  String? imagePath;

  Pet({
    required this.name,
    required this.birthday,
    this.weight = '',
    this.height = '',
    this.chipNumber = '',
    this.gender = '',
    this.breed = '',
    this.imagePath,
  });
}

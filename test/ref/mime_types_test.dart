import 'package:aves/ref/mime_types.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('JFIF extension and MIME type map to JPEG', () {
    expect(MimeTypes.forExtension('.jfif'), MimeTypes.jpeg);
    expect(MimeTypes.forExtension('JFIF'), MimeTypes.jpeg);
    expect(MimeTypes.normalize('image/jfif'), MimeTypes.jpeg);
  });
}
